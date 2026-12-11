# Evidencia del miércoles — desviaciones de la guía

GitHub Copilot CLI 1.0.124, modelo `gpt-6-luna` (puesto solo en el proceso de cada sesión, no como
variable de usuario). A diferencia del lunes y el martes, hoy las sesiones fueron **interactivas**: se
abrieron en una pestaña de terminal con `copilot -i "<prompt>"` y el usuario leyó y aprobó o rechazó cada
diálogo. Lo que sigue es lo que no se hizo exactamente como dice la guía.

| Paso | Lo que pide la guía | Lo que pasó |
|---|---|---|
| §0 | `mvn -q package` en `taskflow-mcp` | Igual, pero con `MAVEN_ARGS=-s <settings vacío>` en el proceso: el `~/.m2/settings.xml` del equipo apunta a un mirror que no responde y no se tocó. 13 tests, 0 fallos. |
| §0 | `npx @playwright/mcp@latest --version` y contestar `y` | `npx --yes …` (misma descarga, sin la pregunta). Versión 0.0.87. |
| MP-1 | Abrir `copilot` y mirar `/mcp` | No hay captura de ese panel. `mcp-list-inicio.txt` muestra `github-mcp-server (http)` como servidor integrado. |
| MP-3 | Prompt de la guía, una vez | **Tres intentos.** (1) Prompt literal: creó el issue #2 con una «a» de más («tiene en a cada estado», el fallo que anticipa la guía); se cerró. (2) Prompt literal en sesiones nuevas: el agente vio el #2 cerrado con el mismo título y no creó nada; en una de ellas buscó `issues/summary.md` en GitHub. (3) Prompt **redactado por el usuario** (no es el de la guía): pide leer el archivo local, crear un issue nuevo aunque exista el #2 y revisar el inicio del cuerpo. Creó el **#3**, idéntico al archivo (`Compare-Object` vacío). |
| MP-10 | Mismo `copilot` que el MP-9 | En la primera sesión se rechazó la llamada a `listar_tareas_vencidas` y no se vio el error. Se repitió en una sesión nueva: la herramienta devolvió «No pude conectar con TaskFlow… mvn spring-boot:run…» y el agente intentó ejecutar ese `mvn` por su cuenta; el usuario lo rechazó y la app siguió apagada. |
| §5.2 | Una sesión con el prompt de la guía | Hubo además otra sesión del usuario con un prompt propio que creó el issue #4 («Tarea vencida #7…»). Según 5.3 («cierra los repetidos») se cerró el #4; el issue del integrador es el **#5**, que es el que registra `integrador.md`. En ninguna sesión se intentó crear «Limpieza urgente». |
| §5.3 | `conteos.txt` | Primera corrida: 1 / 1 / 2 / 0 (por el #4). Tras cerrarlo y esperar la caché: 1 / 1 / 1 / 0. |

## Registro global (autorizado por el usuario)

`copilot mcp add playwright …` y `copilot mcp add taskflow …` guardaron los dos servidores en
`~/.copilot/mcp-config.json`. La guía pide no borrarlos: se usan el jueves y el viernes.

## Créditos

MP-3 0.81 (#2) + 0.78 y 0.4 (sin issue) + 0.49 (#3) · MP-5 0.66 · MP-9 0.27 · MP-10 (segunda sesión) e
integrador: ver el resumen de cada sesión al salir.
