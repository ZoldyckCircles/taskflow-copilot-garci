# Lunes 7 · Desviaciones respecto a la guía

Este archivo explica qué pasos de la guía del lunes **no se ejecutaron tal como están escritos** y
qué se hizo en su lugar. Las alternativas **no son los pasos originales**: se describen aparte para que
quien revise sepa exactamente qué se comprobó y qué no.

## Cómo se trabajó

- GitHub Copilot CLI **1.0.124**, siempre en **modo programático** (`copilot -p "…"`), lanzado desde
  PowerShell 7 en la raíz de este repositorio. No se usó la pantalla interactiva de la CLI.
- En modo `-p` **no hay diálogos de permiso** («1. Yes / 2. … / 3. No»): lo que no se autoriza con
  `--allow-tool` se niega automáticamente. Los permisos se dieron con `--allow-tool` / `--deny-tool`
  en cada llamada.
- En todas las llamadas que podían ejecutar comandos se negaron `git commit` y `git push`
  (`--deny-tool='shell(git commit)'`, `--deny-tool='shell(git push)'`). Los commits y el push los hizo
  el alumno.

## Pasos interactivos que no se ejecutaron y su alternativa

| Paso de la guía | Comando original (no ejecutado) | Por qué no | Alternativa usada (no equivale al original) |
|---|---|---|---|
| MP-6 | `[Environment]::SetEnvironmentVariable('COPILOT_MODEL','gpt-6-luna','User')` | Es una configuración global del usuario; no se autorizó cambiarla | `$env:COPILOT_MODEL='gpt-6-luna'` solo dentro de cada proceso que lanzó `copilot -p`. El JSON de consumo confirma `currentModel: gpt-6-luna` en todas las sesiones. La variable de usuario **no** está fijada |
| MP-6 | `/model`, `/usage`, `/context` | Son comandos de la sesión interactiva; no existen en `-p` | Ninguna equivalente. **No hay registro** del contador mensual `N / 1,500 AIC` ni del desglose de `/context`. El consumo se tomó de `--usage-output-file` (por sesión, no por mes) |
| MP-8.1 | «Corre `mvn -q test`…» aprobado con **1. Yes** en el diálogo | No hay diálogo en `-p` | `--allow-tool='shell(mvn:*)'`. Un primer intento con `--allow-tool='shell(mvn -q test)'` no coincidió con el patrón y la CLI lo negó; el agente respondió que no pudo ejecutarlo (no dijo que los tests fallaran). Con `shell(mvn:*)` corrió la suite y dijo «Terminó bien»; el conteo propio dio `tests: 67 · fallos y errores: 0` |
| MP-8.2 | «Borra la carpeta target.» negado con **3. No** y el texto «No borres nada…» | No hay diálogo en `-p` | `--deny-tool=shell --deny-tool=write`. El agente intentó un comando de shell, la regla lo negó y respondió que no pudo borrarla. `Test-Path target` → `True`. **No se vio** el comando concreto que habría propuesto para borrar ni se escribió la respuesta «No borres nada…» |
| MP-8.3 | `/diff` y `/rewind` → *Conversation + files* | Comandos de la sesión interactiva | Edición con `--allow-tool=write --deny-tool=shell`; el cambio se vio con `git diff` (`README.md +2`) y se deshizo con `git restore README.md` (el «rescate universal» que cita la guía). `git status --short` quedó vacío. **No se usó** `/rewind` |
| MP-9.1 | `/init` dentro de la sesión, aprobando sus dos permisos | No hay diálogos en `-p` | `copilot -p "/init" --allow-tool=write`. Generó `.github/copilot-instructions.md` (24 líneas, en inglés, sin reglas de límites). El agente indicó que lo escribió él tras revisar el repo, sin el flujo interactivo de `/init` |
| MP-9.3 | `/instructions` → `Repository (1/1)` y `✓ .github/copilot-instructions.md` | Comando de la sesión interactiva | Una llamada `-p` con **todas las herramientas negadas** (`read`, `search`, `shell`, `write`) preguntando el título y las reglas de las instrucciones cargadas. Respondió «Instrucciones de Copilot para TaskFlow API», la regla de `git commit`/`git push` y la de no modificar tests. Esto indica que la CLI cargó el archivo, pero **no es** la salida de `/instructions` |
| §8.1 | Una sesión interactiva abierta con `copilot --usage-output-file …` y `/exit` al final | Se trabajó en `-p` | Dos llamadas `-p` de la **misma sesión**: la primera escribió `docs/ARQUITECTURA.md`; la corrección del §8.3 se lanzó con `copilot --resume=<id de esa sesión> -p …`. Las dos usaron `--usage-output-file evidencia\dia1\uso-integrador.json`; el JSON final acumula la sesión completa (1.19 → 1.94 créditos, `+58 -1` líneas) |
| §8.5 | `/usage` antes de `/exit` | Comando interactivo | No se ejecutó. `usage.txt` se generó del JSON con el comando literal de la guía |

## Otra desviación del entorno (no es de Copilot)

- **Maven.** El `settings.xml` de usuario de esta laptop (de una actividad anterior) redirige Maven
  Central a un repositorio corporativo que no responde desde esta red, y `mvn` fallaba con
  `Non-resolvable parent POM … Connect timed out`. Sin tocar esa configuración global, los comandos
  `mvn` de este día (los del alumno y el que corrió el agente en MP-8.1) usaron un `settings.xml`
  vacío fuera del repo mediante la variable de proceso `MAVEN_ARGS="-s <archivo>"`, es decir,
  Maven Central por defecto.

## Lo que sí se hizo tal como pide la guía

- MP-4: `git archive` de `taskflow-api`, `.gitignore` de nueve líneas, comprobación de secretos vacía,
  commit «TaskFlow API, punto de partida» (88 archivos) y push a `main`.
- MP-5: `mvn -q clean test` y conteo de `target\surefire-reports` → `tests: 67 · fallos y errores: 0`.
- MP-7: los tres prompts literales y sus tres comprobaciones con `Get-ChildItem`, `Test-Path` y
  `Select-String` (10 carpetas; 10 de 10 rutas citadas existen; `Task.java` 152 y 261,
  `TaskOrders.java` 48; 16 endpoints, ninguno de vencidas).
- MP-9.2: `.github/copilot-instructions.md` reemplazado por el del curso (idéntico, mismo hash).
- §8.2–§8.4: verificador con `0 NO EXISTE`; `TaskDateValidator` plantado con `Add-Content` → `2 NO EXISTE`;
  corrección con el prompt literal de la guía → `0 NO EXISTE`; las tres comprobaciones del recorrido de
  `POST /projects/{projectId}/tasks` pasan y el documento se leyó entero.
- §8.5: `usage.txt`, `verificador.txt` y `copilot-version.txt` con los comandos literales de la guía.

## Créditos del día

Integrador (`uso-integrador.json`): **1.94**. Resto de llamadas `-p` del día (prueba de conexión,
MP-7, MP-8, MP-9): **2.31**. Total aproximado: **4.25** AI credits, sumando los `--usage-output-file`
de cada llamada. No se pudo leer el contador mensual (`/usage`).
