# MANO KINETIX · Versión educativa en español

> [!NOTE]
> Este repositorio es una **copia adaptada (fork)** del proyecto original **[KinetiX de Xavier Grosjean (reivaxy)](https://github.com/reivaxy/kinetix)**, preparada para construir la mano en el aula de **Tecnología de 4.º de ESO**.
> Añade el **control por voz en español** a la app Android, traduce su interfaz y añade una **web de control en español**. Todo lo demás (piezas 3D, electrónica y firmware) es el trabajo original de su autor.

## Autoría y créditos

| Papel | Quién |
|---|---|
| **Creador del proyecto KinetiX** (diseño, electrónica, firmware, app Android y web de control) | **Xavier Grosjean** ([reivaxy](https://github.com/reivaxy)) |
| **Diseño 3D en el que se basa la mano** | **Mat Bowtell**, autor de la [Kinetic Hand](https://www.thingiverse.com/thing:4618922) |
| **Adaptación educativa y voz en español** | **[susanaoubina](https://github.com/susanaoubina)**, docente de Tecnología |
| **Asistencia en la programación, las pruebas y la documentación** | **Claude Opus 5.5** (modelo de inteligencia artificial de [Anthropic](https://www.anthropic.com)) |

Gracias a Xavier Grosjean por publicar el proyecto completo con licencia abierta y a Mat Bowtell por su diseño. Sin su trabajo esta adaptación no existiría.

---

## Novedades de esta versión

- **Control por voz en español** en la app Android. Cada orden empieza por la palabra **"posición"**, por ejemplo: *"posición abre"*, *"posición cierra"*, *"posición dos"*, *"posición pinza cerrada"*.
- **Interfaz de la app en español**: se muestra automáticamente si el móvil está en español.
- **Se ha eliminado el gesto ofensivo** del control por voz: ninguna palabra lo activa.
- Se mantienen todas las órdenes originales en inglés y francés.
- **11 pruebas automáticas** del reconocimiento de órdenes (`VoiceCommandParserTest.java`).
- **Compilación automática de la APK** con GitHub Actions (workflow *Compilar APK en español*).
- **Web de control en español** (`Apps/ChromeBrowser/index_es.html`): la misma web de control de la mano por Bluetooth desde Chrome o Edge, en español, inglés y francés. Los gestos tienen nombre en español, se aceptan órdenes escritas en español y los dedos aparecen con su nombre (pulgar, índice, corazón, anular y meñique).
- El **firmware de la mano no cambia**: la app y la web envían las mismas órdenes que las originales.

### Web de control en español

Ábrela en **Chrome o Edge** (ordenador o móvil Android) desde un equipo con Bluetooth:

**https://susanaoubina.github.io/kinetix/index_es.html**

No hay que instalar nada, y la página solo se comunica con la mano: sin cookies ni envío de datos a servidores. No funciona en iPhone/iPad ni con Firefox o Safari.

Órdenes que se pueden escribir en el campo *Personalizado*: abre, cierra, pinza, cierra pinza, uno… cinco, vale, ven, rasca, señala, cuernos, te quiero, reposo. También se aceptan las órdenes originales en inglés.

### Órdenes de voz

| Di… | La mano… |
|---|---|
| posición **abre** / **cinco** | Abre todos los dedos |
| posición **cierra** / **puño** | Cierra el puño |
| posición **uno** / **señala** | Señala con el índice |
| posición **dos** / **tres** / **cuatro** | Cuenta con los dedos |
| posición **vale** | Gesto de OK |
| posición **pinza** / **pinza cerrada** | Pinza abierta / cerrada |
| posición **ven** | Gesto de "ven aquí" |
| posición **rasca** | Rasca sin parar hasta la siguiente orden |
| posición **cuernos** / **te quiero** | Gestos de rock y "te quiero" |
| posición **reposo** | Posición de descanso |
| **conecta** | Conecta la app con la mano |

### Archivos modificados respecto al original

| Archivo | Cambio |
|---|---|
| `Apps/Android/app/src/main/java/fr/reivaxy/kinetix/VoiceCommandParser.java` | **Nuevo.** Convierte la frase reconocida en la orden para la mano. |
| `Apps/Android/app/src/main/java/fr/reivaxy/kinetix/HandHandler.java` | Usa `VoiceCommandParser` en lugar del análisis anterior. |
| `Apps/Android/app/src/main/res/values-es/strings.xml` | **Nuevo.** Textos de la app en español. |
| `Apps/Android/app/src/test/java/fr/reivaxy/kinetix/VoiceCommandParserTest.java` | **Nuevo.** Pruebas automáticas. |
| `Apps/Android/app/build.gradle.kts` | Nombre de versión `0.4-PWD-ES`. |
| `.github/workflows/build-apk.yml` | **Nuevo.** Compila la APK en GitHub. |
| `Apps/ChromeBrowser/index_es.html` | **Nuevo.** Web de control en español (la original, `index.html`, no cambia). |
| `README.md` | Este archivo, en español. |

### Cómo conseguir la APK

1. Pestaña **Actions** → workflow **Compilar APK en español**.
2. Abre la ejecución más reciente con la marca verde ✓.
3. En **Artifacts**, descarga **kinetix-espanol-apk** (un .zip que contiene `app-debug.apk`).

Si el móvil tiene instalada la app KinetiX original, hay que desinstalarla antes: las dos usan el mismo identificador con firmas distintas. El móvil debe estar en español y tener descargado el **español para el reconocimiento de voz sin conexión**.

---

## El proyecto original (traducción del README de Xavier Grosjean)

El coste estimado es de menos de 40 $, según dónde se compren las piezas, y el peso es inferior a 300 g.

Lista de materiales (BOM): https://github.com/reivaxy/kinetix/blob/main/hardware/Schematics/BOM.md

Web de control original (inglés y francés): https://reivaxy.github.io/kinetix/ · Versión en español: https://susanaoubina.github.io/kinetix/index_es.html

> [!TIP]
> Las instrucciones detalladas de montaje están en la [wiki del proyecto original](https://github.com/reivaxy/kinetix/wiki).<br/>
>
> Te recomendamos leerlas antes de empezar, para asegurarte de que tienes las herramientas necesarias. No es muy
> difícil, pero si no tienes soldador, no tienes soldador 😉
>
> **Lee con atención el capítulo de piezas sobre los servomotores.** Existen muchas variantes y, por ahora, solo una es compatible.

> [!TIP]
> No hace falta compilar el firmware ni la app Android: los binarios originales están en la [sección de releases del proyecto original](https://github.com/reivaxy/kinetix/releases).
>
> **ATENCIÓN**: según el autor original, el control por voz mediante Bluetooth solo está disponible, por ahora, en la **aplicación ANDROID**. Pronto lo estará también desde una página web abierta en Chrome, en todas las plataformas compatibles con Chrome.
> Existe un prototipo de aplicación para iPhone que permite controlar la mano pulsando botones en la pantalla.

> [!CAUTION]
> El trabajo de este repositorio se publica con la licencia Creative Commons
> Reconocimiento-NoComercial-CompartirIgual 4.0 Internacional (CC BY-NC-SA 4.0).<br/>
> Lee esta licencia para saber qué puedes y qué no puedes hacer con estos archivos (software y
> hardware):<br/>
> https://creativecommons.org/licenses/by-nc-sa/4.0/deed.es<br/><br/>
> La parte 3D de este trabajo se basa en la Kinetic Hand, creada y publicada por Mat Bowtell:<br/>
> https://www.thingiverse.com/thing:4618922<br/><br/>
> Para el autor original, lo más importante es la parte "no comercial": no uses este trabajo para vender nada,
> de ninguna forma, por muy derivado que sea.<br/><br/>
> =============== EXENCIÓN DE RESPONSABILIDAD =============== <br/>
> Esto no es un dispositivo médico. No debe usarse para sustituir una extremidad ausente sin consultar
> antes con profesionales sanitarios si es adecuado.<br/>
> Además, sigue siendo un trabajo en desarrollo y no debería usarse hasta que alcance cierto nivel de
> madurez y de pruebas.<br/>
> Lo construyes y lo usas bajo tu propia responsabilidad.
>
> En el proyecto original se aceptan contribuciones; respeta en lo posible sus [normas de contribución](./CONTRIBUTING.md).

Características principales (en desarrollo): 5 dedos controlados de forma independiente, conexión Bluetooth para controlar los movimientos desde un móvil, edición de ajustes, actualización inalámbrica del firmware (también por wifi) y posibilidad de ampliarla con sensores y más funciones.

Xavier Grosjean ha sido durante varios años maker y miembro de la junta directiva de [la asociación francesa e-Nable](https://e-nable.fr/fr/), y ha trabajado en varios dispositivos impresos en 3D para personas a las que les falta parte de una mano o de un brazo.

El más reciente de esos dispositivos es la [Kinetic Hand, diseñada por Mat Bowtell](https://www.thingiverse.com/thing:4618922). Es fácil de imprimir y montar, y tiene un aspecto más suave y natural que otros dispositivos anteriores, como la Phoenix Unlimbited.

Esos dispositivos se accionan con los músculos y necesitan que la persona conserve una muñeca o un codo funcionales.
Cuando el autor empezó este proyecto, solo existía un dispositivo impreso en 3D, de bajo coste y movido por motores, con toda la documentación necesaria para construirlo: la [Exii Hackberry](https://www.exiii-hackberry.com/).
Es un gran dispositivo, pero al autor le resultó algo difícil de imprimir y montar, con muchas piezas pequeñas y frágiles. Además, sigue siendo algo caro, y pensó que los componentes electrónicos más recientes permitirían ir más allá.

Por eso, en 2023, empezó este proyecto para combinar el nuevo diseño de mano con un microcontrolador moderno que mueve los servomotores. Investigó varias soluciones y esta es la más prometedora.

Sigue siendo, en gran medida, un trabajo en desarrollo:
- La conexión Bluetooth no es segura, y el control por voz funciona con la voz de cualquier persona.
- La tensión de los hilos no es ajustable.
...

Como la Hackberry y a diferencia de la Kinetic, por las fuertes limitaciones mecánicas, la KinetiX no se puede reducir de tamaño para extremidades más pequeñas.
El autor tiene otro proyecto, en fase muy inicial, que podría ayudar en esto: usa un único servo grande para todos los dedos, con capacidades y funciones muy distintas, claro.

Añadiendo una pequeña placa de ampliación ("shield") sobre la placa principal, se pueden ampliar fácilmente sus capacidades. Este vídeo muestra pruebas con un sensor de presión muy sencillo:

https://github.com/user-attachments/assets/475526ec-1bb6-489a-a5ff-d1ec1696035d

Desde el 12 de mayo de 2024 se puede activar con control por voz mediante una aplicación Android. Activa el sonido de este vídeo o no tendrá mucho sentido :)

https://github.com/reivaxy/kinetix/assets/3592991/68d8df24-c723-40e2-a849-26ecd64f889a

Y este fue el primer prototipo, probando la velocidad:

https://github.com/reivaxy/kinetix/assets/3592991/b644f965-3c86-4bcd-a1fd-c3cf471b4016

Consulta la [última release del proyecto original](https://github.com/reivaxy/kinetix/releases/) para descargar la APK original con control por voz en inglés y francés.

---

## Licencia de esta adaptación

Esta adaptación es una obra derivada y se publica con la **misma licencia que el original, [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/deed.es)**: hay que citar al autor original, el uso no puede ser comercial y las obras derivadas deben compartirse con la misma licencia.

Uso educativo: la mano KinetiX es un prototipo para aprender. **No es un dispositivo médico.**
