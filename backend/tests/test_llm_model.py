import os
import unittest
from unittest.mock import Mock, patch

from backend.llm import llm_model
from backend.llm.json_response import JsonFormatResponse


class ModelEngineTests(unittest.TestCase):
    def setUp(self):
        llm_model._structured_model = None

    def tearDown(self):
        llm_model._structured_model = None

    @patch("backend.llm.llm_model.ChatGroq")
    def test_builds_groq_structured_output_with_strict_json_schema(self, chat_groq):
        structured_model = Mock()
        chat_groq.return_value.with_structured_output.return_value = structured_model

        with patch.dict(os.environ, {"GROQ_API_KEY": "test-key"}):
            result = llm_model.get_structured_model()

        chat_groq.assert_called_once_with(
            model="openai/gpt-oss-120b",
            temperature=0,
        )
        chat_groq.return_value.with_structured_output.assert_called_once_with(
            JsonFormatResponse,
            method="json_schema",
            strict=True,
        )
        self.assertIs(result, structured_model)

    def test_run_returns_structured_response_from_model(self):
        response = JsonFormatResponse(
            document_type="invoice",
            workbook={"worksheets": []},
        )
        structured_model = Mock()
        structured_model.invoke.return_value = response
        llm_model._structured_model = structured_model

        result = llm_model.ModelEngine().run("invoice markdown")

        self.assertEqual(result, response)
        structured_model.invoke.assert_called_once_with(
            [
                ("system", llm_model.message),
                ("human", "invoice markdown"),
            ]
        )


if __name__ == "__main__":
    unittest.main()
