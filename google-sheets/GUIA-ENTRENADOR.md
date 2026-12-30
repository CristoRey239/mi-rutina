# Guía: enviar planes a tus atletas y recibir sus registros

La idea: una hoja de Google tuya, «Mis atletas», conecta la app de cada persona con su carpeta de tu Drive.
Las partes 1 a 3 se hacen una sola vez. Usa el computador y siempre la misma cuenta de Google, la que tiene las carpetas.

## Parte 1. Crear la hoja y pegar el código

**Dónde: Google Sheets, en el computador**

1. Entra a https://sheets.new. Se abre una hoja vacía: ponle de nombre «Mis atletas». No uses la planilla de tus entrenamientos ni la de un atleta.
2. En el menú de arriba de esa hoja: **Extensiones → Apps Script**. Se abre otra pestaña, con un editor de código.

**Dónde: la pestaña de Apps Script**

3. Borra todo el texto que aparece (`function myFunction()…`).
4. Abre el archivo `google-sheets/Entrenador.gs` del proyecto, copia todo y pégalo ahí.
5. Opcional: en la línea `var ENTRENADOR = 'tu entrenador';` cambia lo que está entre comillas por tu nombre. Así te verán en la app.
6. Guarda con el ícono del disquete.

## Parte 2. Activarlo

**Dónde: la misma pestaña de Apps Script**

1. Arriba a la derecha: **Implementar → Nueva implementación**.
2. Toca el engranaje junto a «Seleccionar tipo» y elige **Aplicación web**.
3. En «Ejecutar como» elige **Yo**. En «Quién tiene acceso» elige **Cualquier usuario** (no «Cualquier usuario con cuenta de Google»).
4. Toca **Implementar** y luego **Autorizar acceso**. Elige tu cuenta.
5. Si Google dice que no verificó la app, es normal, porque el código es tuyo: **Configuración avanzada → Ir a… (no seguro)**. Marca todos los permisos y continúa.
6. Copia la **URL de la aplicación web**. Termina en `/exec`.

## Parte 3. Volver a la hoja

**Dónde: la pestaña de la hoja «Mis atletas»**

1. Recarga la página y espera unos segundos. Arriba, junto a «Ayuda», aparece un menú nuevo: **Mi Rutina**.

## Parte 4. Agregar a una persona

**Dónde: la hoja «Mis atletas»**

1. **Mi Rutina → Agregar atleta**. Si vuelve a pedir permiso, acéptalo y toca de nuevo «Agregar atleta».
2. La primera vez pide la URL: pega la que termina en `/exec`.
3. Escribe el nombre de la persona.
4. Pide el link de su carpeta. En Google Drive abre la carpeta de esa persona, copia la dirección de la barra del navegador y pégala. Si su planilla está adentro, se usa esa misma, sin borrar nada. Si lo dejas vacío, se crean una carpeta y una planilla nuevas.
5. Abajo aparece una pestaña «Atletas», con una fila por persona. Copia la celda **Invitación** y mándasela solo a ella, por ejemplo por WhatsApp.

## Parte 5. Conectar su app

**Dónde: el celular de la persona**

1. Copia el mensaje completo que le mandaste.
2. En Mi Rutina: **Ajustes → Mi entrenador**, lo pega y toca **Conectar**.
3. Si pregunta si quiere cambiar de planilla, toca **Aceptar**.

## Uso de todos los días

- **Mandar un plan:** en Drive, abre la carpeta de la persona, entra a **Plan** y sube el archivo `.json`. Al abrir la app verá «Tienes un plan nuevo». Vale siempre el último que subiste.
- **Ver sus entrenamientos:** en su planilla, hoja «Registro». Llegan solos cuando guarda.
- **Ver su registro completo:** en su carpeta aparece `registro (fecha).json` cuando toca **Enviar mi registro completo**.
- **Quitarle el acceso:** borra su fila en «Atletas». Sus archivos quedan en tu Drive.

## Cuidados

- La invitación es personal: quien la tenga puede ver ese plan y enviar datos a esa carpeta.
- El registro completo puede traer datos de salud. No compartas esas carpetas.
- Si algún día cambias el código: **Implementar → Gestionar implementaciones → lápiz → Nueva versión**. Así la URL sigue siendo la misma.
