# ZERNYX Quick Notes

ZERNYX Quick Notes es una aplicacion de escritorio desarrollada en Java Swing para guardar notas tecnicas locales de forma simple, rapida y ordenada.

El proyecto fue creado para tecnicos, soporte informatico, mantenimiento, redes, CCTV y administracion de informacion operativa de clientes o equipos.

---

## Autor

Creado por Matias Frutos.

---

## Para que sirve

ZERNYX Quick Notes sirve para registrar informacion tecnica de manera local.

Permite guardar notas relacionadas con:

- Clientes
- Equipos
- PCs
- Notebooks
- Routers
- Switches
- Camaras IP
- NVR/DVR
- Impresoras
- Redes
- Intervenciones tecnicas
- Observaciones de soporte
- Pendientes
- Diagnosticos

---

## Caracteristicas

- Aplicacion Java de escritorio.
- Interfaz grafica con Java Swing.
- No requiere base de datos externa.
- Guarda datos localmente.
- Permite crear notas.
- Permite editar notas.
- Permite eliminar notas.
- Permite buscar notas.
- Permite exportar una nota a TXT.
- Permite exportar todas las notas a TXT.
- Permite copiar una nota al portapapeles.
- Interfaz oscura.
- Proyecto simple y portable.

---

## Requisitos

- Windows 10 o superior.
- Java JDK 17 o superior.
- CMD disponible.

---

## Instalacion

Clonar el repositorio:

git clone https://github.com/tu-usuario/zernyx-quick-notes.git

Entrar a la carpeta:

cd zernyx-quick-notes

Compilar:

build.bat

Ejecutar:

run.bat

---

## Estructura del proyecto

zernyx-quick-notes/
|
|-- src/
|   |-- ZernyxQuickNotes.java
|
|-- data/
|   |-- quick-notes.db
|
|-- exports/
|
|-- build.bat
|-- run.bat
|-- README.md

---

## Almacenamiento local

Las notas se guardan en:

data/quick-notes.db

Las exportaciones se guardan en:

exports/

---

## Campos de una nota

Cada nota permite registrar:

- Cliente
- Titulo
- Categoria
- Prioridad
- Equipo / IP
- Contacto
- Nota / Observaciones
- Fecha de creacion
- Fecha de actualizacion

---

## Uso recomendado

Ejemplos de uso:

1. Registrar datos tecnicos de un cliente.
2. Guardar IPs de equipos.
3. Guardar observaciones de una visita tecnica.
4. Documentar pendientes.
5. Exportar una nota para enviar por correo.
6. Guardar historial simple de soporte.
7. Registrar observaciones de camaras, redes o equipos.

---

## Advertencia

La informacion se guarda localmente sin cifrado.

No se recomienda guardar contrasenas sensibles, claves privadas, tokens o informacion critica sin proteccion adicional.

---

## Roadmap

Mejoras futuras:

- Exportar CSV.
- Exportar PDF.
- Agregar categorias predefinidas.
- Agregar etiquetas.
- Agregar modo claro/oscuro configurable.
- Agregar base SQLite.
- Agregar adjuntos.
- Agregar recordatorios.
- Agregar instalador EXE.
- Agregar busqueda avanzada.
- Agregar backup automatico.

---

## Licencia

MIT License

Copyright (c) 2026 Matias Frutos

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files, to deal in the Software
without restriction, including without limitation the rights to use, copy,
modify, merge, publish, distribute, sublicense, and/or sell copies of the
Software, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED AS IS, WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
THE SOFTWARE.