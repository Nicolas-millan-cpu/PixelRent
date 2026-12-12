PIXELRENT - PROYECTO JAVA 21 / JAVAFX 21 / MAVEN / MYSQL

REQUISITOS
- JDK 21
- IntelliJ IDEA
- MySQL local (por ejemplo, XAMPP)
- Maven integrado de IntelliJ IDEA

PASO 1. BASE DE DATOS
1. Inicia MySQL.
2. Abre phpMyAdmin o MySQL Workbench.
3. Ejecuta el archivo scripts/pixelrent.sql completo.
4. La conexión configurada es:
   URL: jdbc:mysql://localhost:3306/pixelrent?serverTimezone=America/Santiago
   Usuario: root
   Clave: (vacía)
   Si tu MySQL usa otra clave, modifica src/main/java/org/example/pixelrent/bbdd/ConexionBD.java.

PASO 2. ABRIR EN INTELLIJ
1. Descomprime PixelRent.zip.
2. En IntelliJ IDEA selecciona File > Open.
3. Selecciona la carpeta PixelRent (la que contiene pom.xml).
4. Acepta abrir como proyecto Maven y espera la descarga de dependencias.
5. Configura Project SDK = JDK 21.

PASO 3. PROBAR MYSQL
1. Abre src/main/java/org/example/pixelrent/bbdd/PruebaConexion.java.
2. Ejecuta su método main.
3. Debe mostrar: Conexión a PixelRent realizada correctamente.

PASO 4. EJECUTAR
1. Abre src/main/java/org/example/pixelrent/Launcher.java.
2. Ejecuta Launcher.
   También puedes usar la ventana Maven > Plugins > javafx > javafx:run.

FUNCIONAMIENTO
- La pantalla principal usa una distribución compacta de 1080 x 740 y AnchorPane.
- La ventana de clientes también utiliza AnchorPane y controles JavaFX nativos.
- Registra primero uno o más clientes desde GESTIÓN DE CLIENTES.
- En la pantalla principal selecciona un cliente y registra arriendos.
- Los arriendos nuevos siempre se guardan como Reservado.
- Para modificar, selecciona una fila; el código se bloquea.
- Los estados solo pueden mantenerse o avanzar: Reservado > Entregado > Devuelto.
- R4: con 3 o más arriendos asociados al mismo cliente, se aplica 10% a cada arriendo.
  El descuento se recalcula al registrar, modificar, cambiar cliente o eliminar arriendos.
- I4: los indicadores muestran la cantidad de arriendos y la suma de costos finales,
  sin sumar depósitos.
- El depósito de consola de $20.000 es independiente y reembolsable.

NOTAS
- El proyecto utiliza interfaces DAO, DAOImpl y Repository (Repository se conserva por requisito de la pauta).
- Las consultas SQL utilizan PreparedStatement.
- No se incluyen imágenes ni CSS externos; los estilos están en los FXML.
- Los datos de conexión se pueden ajustar en ConexionBD.java.
