# Proyecto final · Semana 3 · GitHub Copilot

**Alumno:** Oscar Garcia Mendoza · **Usuario de GitHub:** `ZoldyckCircles`

## 1. Qué construí

| | Feature | Especificación |
|---|---|---|
| [x] | `GET /reports/progress` — avance por proyecto | [`specs/progress.md`](../specs/progress.md) |

## 2. El pull request

- **URL del PR (mergeado):** https://github.com/ZoldyckCircles/taskflow-copilot-garci/pull/7
- **Commit del merge en `main`:** `58cdc8a Merge pull request #7 from ZoldyckCircles/feature/progress`
- **Comentarios de Copilot code review:** 0 comentarios en línea («No open issues»). El resumen de la revisión trajo una observación, que resultó falsa (fila 2 de la sección 4) y está contestada en el PR.

## 3. Cómo lo hice

| Paso | Qué hice | Evidencia |
|---|---|---|
| Rama y spec | `git switch -c feature/progress` y copié la spec a `specs/` | `git log --oneline main..feature/progress` (antes del merge): `7c51c9f spec: progress (proyecto final)` |
| Implementación | `copilot -p "/crear-endpoint-taskflow …"` con `gpt-6-luna` | `semana3/sesion-implementacion.md` (tiene la línea `Skill "crear-endpoint-taskflow" loaded successfully`) |
| Revisión | agente `revisor` sobre `semana3/proyecto-final.diff` | `semana3/revision.md` (termina con `Veredicto: APROBADO`) |
| Tests | `mvn test` en verde | `Tests run: 80, Failures: 0, Errors: 0, Skipped: 0` |
| Comprobación REST | `verificar.ps1` con `casos-progress.ps1` | sección 5 de este documento |
| Code review | Copilot en el PR | la pestaña *Files changed* del PR |

## 4. Qué hizo el agente y qué corregí yo

| # | Qué hizo mal el agente (archivo) | Quién lo detectó | Cómo quedó corregido |
|---|---|---|---|
| 1 | El slice test desactiva los filtros (`addFilters = false`) y no comprueba el `401` sin token — `ProgresoProyectosControllerTest.java` | revisor (gravedad «Sugerencia», veredicto APROBADO) | No se aplicó, por decisión propia: la spec pide exactamente dos clases de test y el `401` sin token ya lo comprueba `casos-progress.ps1` contra la app real (`[OK] GET /reports/progress sin token responde 401`, sección 5). |
| 2 | Hallazgo falso: «persisten fallos en cinco tests de integración por falta de `@SpringBootConfiguration`» | Copilot review (resumen) | Era falso. Esos tests fallaron solo mientras VS Code estaba abierto, porque su extensión Java compilaba en el mismo `target/classes` que Maven. Con VS Code cerrado, `mvn clean test` da 80 tests en verde y `verificar.ps1` da 12/12 OK. Lo contesté en el PR. Sin cambios de código. |
| 3 | Terminó la sesión con `mvn -q test` en rojo: los mismos 5 tests de integración (`sesion-implementacion.md`) | test | La causa era la misma que en la fila 2, no el código: en una copia del proyecto sin `target/` la suite pasó con 80 tests. Cerré VS Code y corrí `mvn clean test` en el repo: 80 en verde. Lo comprobé antes del commit `80364a5`. Sin cambios de código. |

**Lo que el agente hizo bien a la primera:** los seis archivos de la spec (`ProjectProgressResponse`, `ProjectMapper.aProgreso`, `ProjectService.progresoPorProyecto`, `ReportController` y las dos clases de test nuevas), con el redondeo (1 de 3 da `33.3`), el proyecto sin tareas en `0.0` y el orden por id. No tuve que tocar ninguno, no modificó ningún test existente y `verificar.ps1` pasó 12/12 sin cambios.

## 5. Comprobaciones REST

```text
Repositorio: C:\Users\oskar\taskflow-copilot-garci
URL de la app: http://127.0.0.1:8080
Empaquetando con Maven (mvn -q package -DskipTests), tarda unos segundos...
App arrancando (PID 30508). Esperando a que /info responda...
App lista en 5 s.
[OK]    GET /tasks/overdue devuelve solo la tarea 7
[OK]    GET /tasks/unassigned devuelve las tareas 4 y 6
[OK]    GET /projects/1/summary
[OK]    GET /projects/2/summary
[OK]    GET /projects/3/summary
[OK]    GET /projects/99/summary responde 404
[OK]    GET /projects/1/summary sin token responde 401
[OK]    GET /reports/progress devuelve los 3 proyectos con la semilla
[OK]    El proyecto 1 se llama «Plataforma TaskFlow»
[OK]    Tras pasar la tarea 1 a DONE, el proyecto 1 queda en 2/5 = 40
[OK]    GET /reports/progress sin token responde 401
App detenida (PID 30508).
[OK]    App apagada: el puerto 8080 ya no responde
RESULTADO: 12/12 OK
```

## 6. Créditos de la semana

| Qué | AI credits |
|---|---|
| Usados en diciembre según github.com (incluye semanas anteriores si usaste Copilot antes) | 396 |
| Implementación con la skill (`AI Credits` del PF-2) | 1.64 |
| Revisión del `revisor` (`AI Credits` del PF-3) | 0.49 |
| Correcciones del PF-4 y del PF-6, si hubo (`AI Credits`) | 0 |
