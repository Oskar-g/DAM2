#!/bin/bash
# Se ejecuta la primera vez que arranca el contenedor, después de 01_usuario_jardineria.sql.

sqlplus -s jardineria/1234@//localhost:1521/XEPDB1 "@/opt/jardineria/Tablas_Jardineria.sql"
sqlplus -s jardineria/1234@//localhost:1521/XEPDB1 "@/opt/jardineria/NUEVOSEMPLEADOS.sql"
sqlplus -s jardineria/1234@//localhost:1521/XEPDB1 "@/opt/jardineria/veroficina.sql"
