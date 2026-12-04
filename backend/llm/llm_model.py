from langchain_groq import ChatGroq
from groq import BadRequestError
import os
import threading
import time
from .json_response import JsonFormatResponse
from .system_message import message
from dotenv import load_dotenv
import json

load_dotenv()

# os.environ[...] = None raises TypeError, so a missing key used to crash the
# server at import time rather than reporting itself as a configuration problem.
_groq_key = os.getenv("GROQ_API_KEY")
if _groq_key:
    os.environ["GROQ_API_KEY"] = _groq_key


_structured_model = None
_model_lock = threading.Lock()


def get_structured_model():
    """Return one schema-constrained structuring model for this process.

    Strict JSON Schema avoids tool-call selection and constrains the response
    to the workbook shape expected by the Excel generator.
    """
    global _structured_model
    if _structured_model is not None:
        return _structured_model
    with _model_lock:
        if _structured_model is None:
            if not os.getenv("GROQ_API_KEY"):
                raise RuntimeError(
                    "GROQ_API_KEY is not set; the structuring step cannot run."
                )
            model = ChatGroq(model="openai/gpt-oss-120b", temperature=0)
            _structured_model = model.with_structured_output(
                JsonFormatResponse,
                method="json_schema",
                strict=True,
            )
            print("[INFO] Strict JSON Schema model built (first use)")
        return _structured_model


class ModelEngine:

    def __init__(self):
        self.response = None

    @property
    def structured_model(self):
        return get_structured_model()

    def run(self, markdown : str)->JsonFormatResponse:
        """Invoke the structured model, retrying transient Groq JSON failures.

        Groq structured output intermittently returns an empty generation
        ('json_validate_failed' with empty failed_generation). A short retry
        loop resolves it without failing the whole conversion.
        """
        max_attempts = 3
        last_error = None

        for attempt in range(1, max_attempts + 1):
            try:
                response = self.structured_model.invoke(
                    [
                        ("system", message),
                        ("human", markdown),
                    ]
                )
                if response is None:
                    raise ValueError("Model returned an empty structured response.")
                self.response = JsonFormatResponse.model_validate(response)
                return self.response

            except (BadRequestError, ValueError, KeyError) as e:
                last_error = e
                message_text = str(e)
                transient = (
                    isinstance(e, (ValueError, KeyError))
                    or "json_validate_failed" in message_text
                )
                if not transient or attempt == max_attempts:
                    raise
                print(f"[WARN] LLM attempt {attempt}/{max_attempts} failed, retrying: {message_text[:150]}")
                time.sleep(2 * attempt)

        raise RuntimeError(f"LLM failed after {max_attempts} attempts: {last_error}")

    def save(self, file_name, persist_dir:str = "docs/")->str:
        try:
            os.makedirs(persist_dir, exist_ok=True)
            json_path = os.path.join(persist_dir, f"{file_name}.json")

            with open(json_path, "w", encoding="utf-8") as f:
                json.dump(self.response.model_dump(), f, indent = 4, ensure_ascii=False)

            print(f"[SUCCESS] File Saved at : {json_path}")
            return json_path
        except Exception as e:
            print(f"Exception at file saving: {e}")
