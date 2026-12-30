# Guía: enviar planes a tus atletas y recibir sus registros

Se hace una sola vez, en un computador, con tu cuenta de Google.

## Instalar

1. En Google Sheets crea una hoja nueva, por ejemplo «Mis atletas». No uses la planilla de tus propios entrenamientos.
2. **Extensiones → Apps Script**. Borra lo que aparece, pega todo `Entrenador.gs` y guarda.
3. Si quieres, cambia tu nombre en la línea `var ENTRENADOR = 'tu entrenador';`. Así te verán en la app.
4. **Implementar → Nueva implementación → Aplicación web**. Ejecutar como: **Yo**. Quién tiene acceso: **Cualquier usuario**.
5. Google pide permiso para usar tu Drive y tus planillas. Si avisa que la app no está verificada, es porque el script es tuyo: **Configuración avanzada → Ir a…**
6. Copia la URL que termina en `/exec`.
7. Vuelve a la hoja y recárgala: aparece el menú **Mi Rutina**.

## Agregar un atleta

1. Menú **Mi Rutina → Agregar atleta** (la primera vez te pide la URL del paso 6) y escribe su nombre.
2. Pega el link de su carpeta de Drive, si ya tienes una. Si adentro está su planilla, se sigue usando esa misma, sin borrar nada. Si lo dejas vacío, se crean una carpeta y una planilla nuevas.
3. En la hoja «Atletas» copia su **Invitación** y mándasela solo a esa persona.
4. En su app: **Ajustes → Mi entrenador**, pega el mensaje y toca **Conectar**. Si ya guardaba en su planilla y la app pregunta si quiere cambiarla, que toque **Aceptar**.

## Enviar un plan

Abre la carpeta del atleta (el link está en la hoja «Atletas»), entra a la subcarpeta **Plan** (se crea sola) y sube el archivo `.json`. Al abrir la app con internet verá «Tienes un plan nuevo». Siempre vale el último archivo que subiste.

## Recibir

- **Entrenamientos:** cada vez que guarda uno, llega a su planilla, en la hoja «Registro».
- **Registro completo:** cuando toca **Enviar mi registro completo**, llega un archivo `registro (fecha).json` a su misma carpeta.

## Quitar el acceso

Borra su fila en «Atletas». La invitación deja de funcionar; sus archivos quedan en tu Drive.

## Cuidados

- La invitación es personal: quien la tenga puede ver ese plan y enviar datos a esa carpeta.
- El registro completo puede traer datos de salud. No compartas esas carpetas.
- Si cambias el script: **Implementar → Gestionar implementaciones → Editar → Nueva versión**. Así la URL no cambia.
