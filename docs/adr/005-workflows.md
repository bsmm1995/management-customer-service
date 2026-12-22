# ADR 005 · Atención en ventanilla e historial de contratos

**Estado** Aceptado

## Decisión

Todo lo que un cajero hace por un cliente empieza con un turno. Estar asignado a una caja, haberla abierto y atender un turno son tres cosas distintas, y cada una se comprueba por separado.

| Actor | Operaciones y límites |
| --- | --- |
| Administrador | Crea personal activo, aprueba cuentas pendientes, edita o bloquea personal, mantiene cajas, planes y formas de pago, consulta el dashboard, anula pagos y archiva contratos terminados. |
| Gestor | Propone personal, ve sus propias solicitudes pendientes, busca cajeros activos, asigna los puestos de las cajas y dirige los turnos en espera. |
| Cajero | Mantiene clientes, abre una caja asignada, inicia un turno asignado y completa la operación de facturación correspondiente. |
| Cliente | Se registra con un turno de contratación, ve sus turnos y solicita otros servicios. |

El registro propio y la ventanilla emiten turnos con [TicketIssuanceUseCase](../../Backend/src/main/java/com/managementcustomerservice/queue/application/port/in/TicketIssuanceUseCase.java). Un cliente creado en ventanilla puede no tener una cuenta de acceso. Una identificación sigue siendo única incluso después de dar de baja al cliente. Suspender es reversible y dar de baja oculta el registro. Ninguna de las dos se permite con turnos sin terminar, y dar de baja exige además no tener un contrato vigente.

## Transiciones de estado

- Una caja tiene dos puestos para cajeros y una sesión a la vez. Abrirla bloquea su fila y comprueba la asignación, la sesión anterior y cualquier turno sin terminar. El mismo cajero puede retomar una caja que dejó abierta en una sesión anterior, por ejemplo si cerró el navegador y la sesión venció. Recargar la página conserva la sesión y la caja.
- Un turno pasa de WAITING a IN_PROGRESS y a COMPLETED. Un gestor puede retirar un turno en espera. Cada prefijo tiene su propio contador, con hasta 9.999 códigos por día. Los prefijos están definidos en [TicketType](../../Backend/src/main/java/com/managementcustomerservice/queue/domain/model/TicketType.java).
- [ContractService](../../Backend/src/main/java/com/managementcustomerservice/billing/application/service/ContractService.java) y [PaymentService](../../Backend/src/main/java/com/managementcustomerservice/billing/application/service/PaymentService.java) comprueban el actor. [TicketCompletionUseCase](../../Backend/src/main/java/com/managementcustomerservice/queue/application/port/in/TicketCompletionUseCase.java) hace coincidir turno, cliente, cajero, sesión y operación. Completar el turno y registrar el resultado comparten una transacción. Un fallo posterior debe revertir ambos cambios.
- La contratación crea ACTIVE. Un cambio de plan marca la fila anterior como REPLACED e inserta RENEWED enlazada por previous_id, y conserva la fecha de fin y la forma de pago. Un cambio de forma de pago actualiza la fila actual. La cancelación registra CANCELLED y la fecha de Ecuador. Cada pago tiene un turno único y un valor en USD que cubre meses completos del precio guardado en el contrato.

## Límites del modelo

Los planes y las formas de pago empiezan con valores iniciales. No se puede dar de baja un elemento que usa un contrato vigente. Los pagos no llevan datos de tarjetas ni emiten factura. Un cliente puede tener varios contratos. Ningún proceso cierra los contratos vencidos. Dejan de estar vigentes porque cada regla compara la fecha de fin con la de hoy.

## Verificación

La [página de requisitos](../requirements.md) describe cómo probar cada paso. Las pruebas de integración comprueban que un segundo cajero no pueda abrir una caja en uso.
