import os

from fastapi import APIRouter, Depends, HTTPException, UploadFile, status
from fastapi.responses import FileResponse
from ..auth.oauth2 import get_current_user
from ..db.models import AuthUser
from ..services.file_service import FileService
from ..services.excel_service import ExcelService
from ..services.user_storage import UserStorage, safe_document_name

router = APIRouter(
    prefix="/excel",
    tags=["PDF 2 EXCEL"]
)

XLSX_MIME = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"


@router.post("/generate")
async def excel_generator(
    file: UploadFile,
    excel_filename: str,
    current_user: AuthUser = Depends(get_current_user),
):
    upload_name = safe_document_name(file.filename or "document.pdf")
    if os.path.splitext(upload_name)[1].lower() != ".pdf":
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail="Only PDF documents can be converted.",
        )
    output_name = safe_document_name(excel_filename, strip_extension=True)
    storage = UserStorage.for_user(current_user.id)
    storage.ensure_directories()

    try:
        file_path = await FileService().save(file, str(storage.uploads))
    except OSError as error:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail="Could not save the uploaded file on the server.",
        ) from error

    service = ExcelService(file_path, output_name, storage)
    try:
        excel_file_path = await service.convert()
    except ValueError as e:
        raise HTTPException(status_code=422, detail=str(e))
    except RuntimeError as e:
        # Missing credentials and similar configuration faults — not the user's
        # document's fault, and retrying the upload will not help.
        raise HTTPException(status_code=503, detail=str(e))
    except Exception as e:
        raise HTTPException(
            status_code=502,
            detail=f"The conversion pipeline failed: {e}"
        )

    return {
       "status" : "Excel File Generated Successfully",
       "file" : output_name,
       "saved_at" : excel_file_path,
       "download_url": f"/excel/download/{output_name}",
       # The name this document answers to in /query — lets the client select it
       # in the Ask screen straight after converting.
       "source": os.path.basename(service.md_path) if service.md_path else None,
       "indexed": service.indexed,
    }


@router.get("/download/{filename}", tags=["PDF 2 EXCEL"])
def download_excel(
    filename: str,
    current_user: AuthUser = Depends(get_current_user),
):
    """Serve a previously generated workbook so mobile clients can save it."""
    safe_name = safe_document_name(filename, strip_extension=True)
    storage = UserStorage.for_user(current_user.id)
    file_path = storage.excel / f"{safe_name}.xlsx"

    if not file_path.is_file():
        raise HTTPException(
            status_code=404,
            detail=f"No generated excel found for '{safe_name}'"
        )

    return FileResponse(
        path=str(file_path),
        media_type=XLSX_MIME,
        filename=f"{safe_name}.xlsx"
    )
