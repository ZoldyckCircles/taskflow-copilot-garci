# Evidencia del martes — desviaciones de la guía

GitHub Copilot CLI 1.0.124 se usó en modo no interactivo (`copilot -p`), con `COPILOT_MODEL=gpt-6-luna`
puesto solo en el proceso (no como variable de usuario). Los comandos de barra que solo existen en la
sesión interactiva no se pudieron ejecutar tal cual. Esta tabla dice qué pedía la guía y qué se hizo en
su lugar; lo de la segunda columna **no** es el paso original.

| Paso de la guía | Lo que pide la guía | Lo que se hizo en su lugar |
|---|---|---|
| Checklist | `~/.copilot/settings.json` con los subagentes en `inherit` | Se creó tal cual, con autorización individual del usuario (es configuración global). Antes se intentó a nivel de repositorio con `copilot config --local` y la CLI lo rechazó: esa clave no se puede fijar por repositorio. |
| MP-2 | `/usage` al empezar el día → `usage-dia2-inicio.txt` | No ejecutado (`/usage` es interactivo). No existe ese archivo. Ver `usage.txt`. |
| MP-2, MP-4, MP-7, MP-9, §5.3 | Permisos aprobados en los diálogos de la CLI | En `-p` no hay diálogos: se pasaron con `--allow-tool=write --allow-tool='shell(mvn:*)'` y se negaron `shell(git commit)` y `shell(git push)`. |
| MP-5 | `/review` con alcance | Se lanzó como `copilot -p "/review …"` con escritura negada y solo `git diff`/`git log` permitidos. Devolvió dos hallazgos, ambos descartados con comandos del checklist. |
| MP-6 | `/clear` y `/plan …` | Sesión nueva en lugar de `/clear`. `-p "/plan …"` **no** entró en modo plan: el agente intentó implementar y, con la escritura negada, intentó escribir los archivos con un script de Python por la shell (la CLI lo bloqueó; no cambió nada). Se repitió con la opción `--plan`, que sí deja al agente en modo plan (`plan.md` en la carpeta de la sesión). |
| MP-6 | «Suggest changes» en el diálogo del plan | Se envió el mismo pedido como un `-p` sobre la misma sesión (`--plan --resume=…`). |
| MP-7 | Aceptar el plan en el diálogo | `--mode interactive --resume=…` con «Acepto el plan. Impleméntalo tal cual.» |
| §5.1–5.2 | Abrir el PR y pedir Copilot code review en github.com | Hecho en github.com desde el navegador integrado de la app, con la sesión iniciada por el usuario (no hay `gh` instalado). |
| §5.3 | `/clear` y el prompt de la guía | Sesión nueva con el prompt literal; se le permitió el MCP de GitHub de la CLI para leer el PR. La respuesta al comentario rechazado se publicó en el PR a pedido del usuario. |
| §5.6 | `/usage` al final, copiado a `usage.txt` | No ejecutado. `usage.txt` es un sustituto con los créditos de `--usage-output-file` de cada sesión. |
| Todo `mvn` | `mvn` con la configuración de Maven del equipo | El `~/.m2/settings.xml` del equipo apunta a un mirror que no responde. Sin tocarlo, se pasó a cada proceso `MAVEN_ARGS=-s <settings vacío>` para usar Maven Central. |

## Lo que sí se hizo como dice la guía

- Ramas `feature/overdue` y `feature/unassigned`, specs copiadas del repositorio del curso y commits con
  los mensajes de la guía.
- Checklist de 6 puntos en ambos endpoints, incluido `mutar-orden.ps1` (MUTANTE → `BUILD FAILURE` →
  RESTAURADO). En overdue falló el punto 4 (`$[1]` en el slice) y se corrigió con el follow-up de la guía.
- Experimento `experimento/rompelo` (`isBefore` → `isAfter`): lo detectó un test de hoy; el agente arregló
  `Task.java` sin tocar tests. La rama se descartó.
- PR #1 revisado por Copilot: un comentario (probar el orden en `TaskControllerTest`), rechazado según la
  tabla de §5.3; las dos frases de `specs/overdue.md` se corrigieron. Merge commit en `main`.
- `suite-main.txt`: 72 tests, `BUILD SUCCESS`. `comprobacion.txt`: `overdue: 7`, `unassigned: 4, 6`,
  `sin token: 401`.
