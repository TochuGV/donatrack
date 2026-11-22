# Almacenamiento de imágenes (`frontend-service`)

`frontend-service` guarda en base de datos (`donaciones-service`) únicamente **claves relativas** (por ejemplo `bienes/<uuid>.png` o `entregas/<uuid>.webp`) o rutas estáticas internas (`/images/...`), nunca URLs absolutas hardcodeadas al proveedor. Al renderizar vistas o respuestas JSON, `ImagenesUrl.normalizar(...)` resuelve la clave anteponiendo `APP_STORAGE_PUBLIC_BASE_URL`.

## Variables de entorno

| Variable | Default | Descripción |
| --- | --- | --- |
| `APP_STORAGE_PROVIDER` | `local` | Proveedor de almacenamiento: `local` (sistema de archivos) o `azure` (Azure Blob Storage / Azurite). |
| `APP_STORAGE_LOCATION` | `uploads` | Directorio local donde se guardan las imágenes cuando `provider=local`. |
| `APP_STORAGE_PUBLIC_BASE_URL` | `/uploads` | Prefijo público que se antepone a las claves relativas al renderizar imágenes. |
| `APP_STORAGE_MAX_IMAGE_SIZE_BYTES` | `5242880` | Tamaño máximo por imagen en bytes (5 MB por defecto). |
| `AZURE_STORAGE_CONNECTION_STRING` | *(vacío)* | Connection string de Azure Storage o Azurite (obligatorio si `provider=azure`). |
| `AZURE_STORAGE_CONTAINER` | `donatrack` | Nombre del contenedor de blobs. |
| `AZURE_STORAGE_PUBLIC_ACCESS_BLOB` | `true` | Si es `true`, intenta crear el contenedor con acceso público `BLOB` y verifica la ACL efectiva al iniciar. |

## Validaciones al inicio (fail-fast y ACL)

1. **Base pública obligatoria en modo Azure (`WebConfig`):** si `APP_STORAGE_PROVIDER=azure` y `APP_STORAGE_PUBLIC_BASE_URL` está vacío o mantiene el default `/uploads`, la aplicación falla al arrancar con `IllegalStateException`. Se admiten tanto URLs absolutas (`https://...` o `http://localhost:10000/...` en local) como rutas relativas distintas de `/uploads` (por ejemplo `/blobs` detrás de un reverse proxy).
2. **Verificación de ACL real (`AzureStorageConfig`):** cuando `AZURE_STORAGE_PUBLIC_ACCESS_BLOB=true`, luego de crear o comprobar la existencia del contenedor se consulta `containerClient.getAccessPolicy().getBlobAccessType()`. Si el contenedor quedó `PRIVATE` (porque ya existía privado o por restricción de la cuenta Azure) o no se puede leer la ACL, se registra un log `ERROR` explícito advirtiendo que las imágenes públicas (landing y mapa de entregas) van a fallar.

## Desarrollo local con Docker Compose y Azurite: dos hosts distintos

Cuando corrés el stack con Docker Compose usando Azurite (`provider=azure`), hay **dos hosts distintos** que no deben mezclarse:

- **`AZURE_STORAGE_CONNECTION_STRING` usa `azurite:10000`:** el servidor `frontend-service` corre dentro de la red interna de Docker y se comunica con el emulador por el nombre del servicio (`http://azurite:10000/devstoreaccount1`).
- **`APP_STORAGE_PUBLIC_BASE_URL` usa `localhost:10000`:** esa URL termina en el atributo `<img src="...">` que descarga el navegador del usuario desde el host. El navegador no puede resolver el DNS interno `azurite`, pero sí llega al puerto publicado `localhost:10000`.

Ejemplo de `.env` para `frontend-service` en local con Azurite:

```env
APP_STORAGE_PROVIDER=azure
APP_STORAGE_PUBLIC_BASE_URL=http://localhost:10000/devstoreaccount1/donatrack
AZURE_STORAGE_CONTAINER=donatrack
AZURE_STORAGE_PUBLIC_ACCESS_BLOB=true
AZURE_STORAGE_CONNECTION_STRING=DefaultEndpointsProtocol=http;AccountName=devstoreaccount1;AccountKey=Eby8vdM02xNOcqFlqUwJPLlmEtlCDXJ1OUzFT50uSRZ6IFsuFq2UVErCz4I6tq/K1SZFPTOtr/KBHBeksoGMGw==;BlobEndpoint=http://azurite:10000/devstoreaccount1;
```

## Producción / Azure Storage real

- Habilitá **"Allow Blob anonymous access"** en la Storage Account si vas a servir las imágenes públicas directamente desde Blob Storage (`AZURE_STORAGE_PUBLIC_ACCESS_BLOB=true`).
- Configurá `APP_STORAGE_PUBLIC_BASE_URL=https://<tu-cuenta>.blob.core.windows.net/<tu-contenedor>` (o el dominio de tu CDN / reverse proxy).
- Si la cuenta bloquea acceso anónimo a blobs, el contenedor se va a crear privado y verás un `ERROR` en el arranque; en ese escenario tenés que habilitar acceso público a blobs o exponer un proxy/SAS.
