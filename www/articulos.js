// Artículos de Aprende. Solo contenido: la pantalla los dibuja en index.html (renderArticulo).
// Para agregar uno, copia la forma de los demás. En los textos sirven **negrita**, *cursiva* y [enlace](https://…).
// contenido: texto · {lista} · {pasos} · {tabla:{cab, filas}} · {cita} · {datos} · {preguntas} · {calculadora:'gtg'} · {faseActual:true}
// Una sección con "abierta" se ve siempre completa; las demás se despliegan al tocarlas.
window.ARTICULOS = [
  {
    "id": "atr",
    "titulo": "¿Qué es ATR?",
    "resumen": "Acumular, transformar, realizar",
    "bajada": "Una forma de ordenar tu plan en bloques.",
    "simple": "Primero juntas base, después la conviertes en fuerza para tus elementos y al final bajas la carga para rendir. ATR son las iniciales de Acumulación, Transformación y Realización.",
    "fuentes": "Issurin (2010), *Sports Medicine* 40(3), [DOI](https://doi.org/10.2165/11319770-000000000-00000) · Issurin (2016), *Sports Medicine* 46(3), [DOI](https://doi.org/10.1007/s40279-015-0425-5) · Kiely (2010), carta crítica, *Sports Medicine* 40(9), [DOI](https://doi.org/10.2165/11535130-000000000-00000) · Mølmen y otros (2019), *Open Access Journal of Sports Medicine* 10, [DOI](https://doi.org/10.2147/OAJSM.S180408). Consultadas en PubMed. Las duraciones, series y descargas del ejemplo son experiencia de entrenadores.",
    "boton": {
      "texto": "Ver en qué bloque estoy",
      "ir": "plan"
    },
    "secciones": [
      {
        "titulo": "Qué es",
        "abierta": true,
        "contenido": [
          "Un plan largo se divide en bloques de pocas semanas. Cada bloque se dedica a pocas cosas y prepara el siguiente. A ese plan completo se le llama **macrociclo**, y a cada bloque, **mesociclo**.",
          {
            "lista": [
              "**Acumulación (2 a 6 semanas).** Harto volumen, es decir, muchas series en total, con intensidad moderada. Buscas músculo, fuerza general y técnica en versiones fáciles.",
              "**Transformación (2 a 4 semanas).** Menos series y más difíciles. Trabajas la versión del elemento que quieres lograr, con descansos largos.",
              "**Realización (1 a 2 semanas).** Poco volumen y mucha calidad. Llegas fresco al test o a la competencia."
            ]
          }
        ]
      },
      {
        "titulo": "Por qué funciona",
        "abierta": true,
        "contenido": [
          "Mejorar todo a la vez es difícil, porque el cansancio de una cosa frena a la otra. Al concentrar cada bloque, le das al cuerpo una señal más clara. La idea también supone que lo ganado no se pierde al tiro: la fuerza de base duraría más que la puesta a punto, y por eso el bloque corto queda pegado al test."
        ]
      },
      {
        "titulo": "Cómo aplicarlo paso a paso",
        "contenido": [
          {
            "pasos": [
              "Elige un elemento principal y la fecha del test.",
              "Cuenta las semanas hacia atrás: primero ubica la Realización, luego la Transformación, y lo que queda es Acumulación.",
              "Haz un test inicial (T0) descansado.",
              "Deja una semana de **descarga** al final de los bloques largos: mismos ejercicios, cerca de la mitad de las series.",
              "Repite el mismo test al cerrar cada bloque."
            ]
          }
        ]
      },
      {
        "titulo": "Ejemplo: 12 semanas para front lever",
        "contenido": [
          "Punto de partida: 3 s de front lever full y 15 s de advanced tuck. El **RIR** son las repeticiones que te quedaban al parar. En un hold se cuentan segundos: «RIR 3 s» es soltar cuando aún podías aguantar 3 s más.",
          {
            "tabla": {
              "cab": ["Bloque", "Semanas", "Trabajo principal, 2 a 3 días por semana", "RIR"],
              "filas": [
                [
                  "Acumulación",
                  "1 a 5",
                  "Advanced tuck 5 × 10 s · remo en tuck 4 × 8 · dominadas 4 × 7",
                  "3 a 4 s en holds, 2 a 3 en reps"
                ],
                [
                  "Transformación",
                  "6 a 10",
                  "Half 5 × 5 s · full 4 × 2 s · dominadas con lastre 4 × 4",
                  "1 a 2 s en holds, 2 en reps"
                ],
                ["Realización", "11 y 12", "Full 4 × 2 s · half 2 × 4 s · dominadas 2 × 4", "1 s en holds, 3 en reps"]
              ]
            }
          },
          "Las semanas 5 y 10 son de descarga. Haces el test de full al final de ellas (T1 y T2) y otra vez al cerrar la 12 (T3), siempre después de 1 o 2 días suaves. En este ejemplo la Transformación dura 5 semanas porque incluye su descarga."
        ]
      },
      {
        "titulo": "Si pierdes una semana",
        "contenido": [
          {
            "lista": [
              "**Por viaje o trabajo:** retoma donde quedaste, con cerca de un tercio menos de series los primeros días. No recuperes las sesiones perdidas juntándolas.",
              "**Por enfermedad o dolor:** vuelve cuando estés bien y empieza más suave.",
              "**Si no puedes mover la fecha:** acorta la Acumulación, no la Realización."
            ]
          },
          "Esto es criterio de entrenadores, no una regla probada."
        ]
      },
      {
        "titulo": "Cuándo usarlo y cuándo no",
        "contenido": [
          "**Sirve** si ya entrenas con constancia, tienes una meta principal y una fecha. **No hace falta** si llevas pocos meses, porque con un plan simple y parejo se avanza bien. Tampoco calza si quieres mejorar muchas cosas al mismo tiempo."
        ]
      },
      {
        "titulo": "Errores comunes",
        "contenido": [
          {
            "lista": [
              "Ir al fallo en Acumulación y llegar cansado al bloque siguiente.",
              "Agregar ejercicios en Realización porque te sientes bien.",
              "Saltarte la descarga o el test.",
              "Cambiar la forma de medir entre un test y otro."
            ]
          }
        ]
      },
      {
        "titulo": "Preguntas frecuentes",
        "contenido": [
          {
            "preguntas": [
              ["¿Pierdo lo que no entreno en un bloque?", "Puede bajar un poco. Por eso se mantiene con 1 o 2 series por semana."],
              ["¿Puedo repetirlo?", "Sí. Después de unas semanas livianas partes otra vez, con el último test como nuevo T0."],
              ["¿Y si no mejoré?", "Revisa sueño, constancia y técnica antes de sumar más series."]
            ]
          }
        ]
      },
      {
        "titulo": "Qué dice la evidencia",
        "contenido": [
          "En deportes de resistencia, una revisión con metaanálisis encontró ventajas pequeñas frente al plan tradicional, pero con estudios chicos y de baja calidad. El autor que más ha difundido el modelo reporta beneficios también en fuerza. Otros investigadores critican que varias de sus bases, como cuánto dura cada ganancia, tienen poca prueba directa. No encontré estudios en front lever. Es una buena forma de ordenar, no la única."
        ]
      },
      {
        "titulo": "Conéctalo con tu plan",
        "abierta": true,
        "contenido": [
          {
            "faseActual": true
          }
        ]
      }
    ]
  },
  {
    "id": "gtg",
    "titulo": "Método GTG",
    "resumen": "Practicar seguido sin cansarte",
    "bajada": "Grease the groove, o «engrasar el movimiento».",
    "simple": "Haces pocas reps, muchas veces en el día y siempre fresco. Practicas la fuerza como quien practica un instrumento.",
    "fuentes": "Tsatsouline, *The Naked Warrior* (2003) · [Breaking Muscle](https://breakingmuscle.com/learn/greasing-the-groove-how-to-make-it-work-for-you), guía de entrenadores · Grgic y otros (2018), *Sports Medicine* 48(5), [DOI](https://doi.org/10.1007/s40279-018-0872-x) · Ralston y otros (2018), *Sports Medicine - Open* 4, [DOI](https://doi.org/10.1186/s40798-018-0149-9). Los dos estudios, consultados en PubMed, son sobre frecuencia de entrenamiento. No encontré estudios que prueben el GTG directamente.",
    "boton": {
      "texto": "Ver mi plan",
      "ir": "plan"
    },
    "secciones": [
      {
        "titulo": "Qué es",
        "abierta": true,
        "contenido": [
          "Lo popularizó el entrenador Pavel Tsatsouline. En vez de una sesión larga que te deja cansado, repartes series cortas durante el día. Cada una queda lejos del **fallo**, que es el punto en que ya no puedes hacer otra repetición."
        ]
      },
      {
        "titulo": "Por qué funciona",
        "abierta": true,
        "contenido": [
          "Hay dos explicaciones:",
          {
            "lista": [
              "**Práctica.** La fuerza también es una habilidad. Repetir un gesto con buena técnica te ayudaría a coordinarlo mejor. Es la explicación de sus entrenadores.",
              "**Más volumen.** Al repartir, juntas más reps buenas en la semana. Los estudios sobre frecuencia van por aquí: entrenar más días se asocia a más fuerza, pero la ventaja casi desaparece cuando el total de trabajo es igual."
            ]
          }
        ]
      },
      {
        "titulo": "La receta base",
        "abierta": true,
        "contenido": [
          {
            "datos": [
              ["50 %", "de tu máximo por serie, hacia abajo"],
              ["4 a 8", "series en el día"],
              ["15 min", "o más entre series"]
            ]
          },
          "Son números de entrenadores, no de laboratorio. Lo importante es que cada serie salga limpia y rápida."
        ]
      },
      {
        "titulo": "Calculadora",
        "abierta": true,
        "contenido": [
          "Escribe tu máximo y cuántas series harás. No se guarda en tus registros.",
          {
            "calculadora": "gtg"
          }
        ]
      },
      {
        "titulo": "Cómo aplicarlo paso a paso",
        "contenido": [
          {
            "pasos": [
              "Elige **un** ejercicio; dos como máximo.",
              "Mide tu máximo un día descansado.",
              "Reparte las series en mañana, tarde y noche. Haz un calentamiento breve antes de la primera.",
              "Hazlo 4 o 5 días por semana, durante 2 a 4 semanas.",
              "Descansa 1 o 2 días y vuelve a medir."
            ]
          }
        ]
      },
      {
        "titulo": "Ejemplo 1: dominadas, 4 semanas",
        "contenido": [
          "Máximo inicial: 10 reps.",
          {
            "tabla": {
              "cab": ["Semana", "Días", "Series × reps", "Total al día"],
              "filas": [
                ["1", "4", "4 × 5", "20"],
                ["2", "5", "5 × 5", "25"],
                ["3", "5", "6 × 5", "30"],
                ["4", "3", "4 × 4", "16"]
              ]
            }
          },
          "Al final de la semana 4 descansas 2 días y mides de nuevo. Si ahora haces 12, tus próximas series son de 6. Si sigues en 10, no subas reps: revisa si llegabas cansado a las series.",
          "**Cómo subir.** Primero agrega series, después días y al final reps. Cambia una sola cosa por semana."
        ]
      },
      {
        "titulo": "Ejemplo 2: hold de front lever, 2 semanas",
        "contenido": [
          "Máximo: 4 s con la cadera alineada. Haces holds de 2 s.",
          {
            "lista": ["**Semana 1:** 4 días, 4 holds de 2 s.", "**Semana 2:** 4 días, 6 holds de 2 s."]
          },
          "Descansas 2 días y mides. Si la cadera cae antes de los 2 s, usa una versión más fácil."
        ]
      },
      {
        "titulo": "Cómo restarlo de tu sesión",
        "contenido": [
          "El GTG cuenta como volumen. Si haces GTG de dominadas, baja las dominadas de tu sesión. Una regla simple de partida: quita la mitad de sus series mientras dure el ciclo y deja igual el resto. Si llegas pesado al entrenamiento, el que sobra es el GTG."
        ]
      },
      {
        "titulo": "Cuándo usarlo y cuándo no",
        "contenido": [
          "**Sirve** para subir reps de dominadas, fondos o flexiones, o para afinar un elemento que ya te sale, si tienes barra o paralelas a mano durante el día.",
          "**No lo uses** si:",
          {
            "lista": [
              "Tienes dolor de codo, hombro o muñeca.",
              "Estás en una semana de carga alta o cerca de un test.",
              "Todavía no te sale una rep con buena técnica. Trabaja primero una versión más fácil."
            ]
          }
        ]
      },
      {
        "titulo": "Señales para parar",
        "contenido": [
          {
            "lista": [
              "La rep sale más lenta que la primera del día: corta por hoy.",
              "Pierdes la técnica: corta por hoy.",
              "Dos días seguidos te sientes peor que al partir: descansa 2 días.",
              "Aparece dolor en una articulación: detén el ciclo. Si sigue, consulta a un profesional de la salud."
            ]
          }
        ]
      },
      {
        "titulo": "Errores comunes",
        "contenido": [
          {
            "lista": [
              "Convertir cada serie en un test.",
              "Hacer GTG de tres ejercicios a la vez.",
              "Juntar todas las series en media hora.",
              "No contarlo dentro de tu plan."
            ]
          }
        ]
      },
      {
        "titulo": "Preguntas frecuentes",
        "contenido": [
          {
            "preguntas": [
              ["¿Sirve para ganar músculo?", "No es su foco. Para eso suelen convenir series más cercanas al fallo."],
              ["¿Y si mi máximo es 1 o 2?", "Haz series de 1. Si te cuesta mantener la técnica, usa una banda o haz bajadas lentas."],
              ["¿Puedo hacerlo siempre?", "Mejor por ciclos cortos: los codos y los hombros también necesitan pausas."]
            ]
          }
        ]
      },
      {
        "titulo": "Conéctalo con tu plan",
        "abierta": true,
        "contenido": ["Mira qué fase te toca. Suele calzar mejor en semanas de carga media. Si tienes entrenador, cuéntale antes de sumarlo."]
      }
    ]
  },
  {
    "id": "objetivos",
    "titulo": "Entrenamiento con objetivos",
    "resumen": "Cómo elegir una meta y medirla",
    "bajada": "Una meta clara decide qué entrenas y qué dejas fuera.",
    "simple": "Elige pocas metas, ponles un número y una fecha, y mide siempre igual. Después concéntrate en lo que haces cada semana.",
    "fuentes": "Williamson y otros (2024), *International Review of Sport and Exercise Psychology* 17(2), [DOI](https://doi.org/10.1080/1750984X.2022.2116723). Los plazos, la frecuencia de los tests y el máximo de 3 metas son experiencia de entrenadores.",
    "boton": {
      "texto": "Ver mi progreso",
      "ir": "progreso"
    },
    "secciones": [
      {
        "titulo": "Qué es",
        "abierta": true,
        "contenido": [
          "Entrenar con objetivos es decidir primero a dónde vas y armar el plan desde ahí. Hay tres tipos de meta, y se usan juntas:",
          {
            "lista": [
              "**De resultado:** ganar una competencia. Depende también de los demás.",
              "**De rendimiento:** tu propio número, como 6 s de front lever.",
              "**De proceso:** lo que controlas cada día, como hacer tus 3 sesiones o mantener los codos estirados."
            ]
          }
        ]
      },
      {
        "titulo": "Por qué funciona",
        "abierta": true,
        "contenido": [
          "Una meta te ayuda a elegir. Si vas por el front lever, ya sabes qué ejercicios van primero y cuáles pueden esperar. Además, te da con qué comparar.",
          "La investigación tiene un matiz importante. En una revisión de estudios en deporte, las metas de **proceso** fueron las que más ayudaron al rendimiento, bastante más que las de resultado. También encontró que una meta muy específica no fue claramente mejor que una más abierta. Por eso aquí el número sirve para **medir**, y el proceso, para **avanzar**."
        ]
      },
      {
        "titulo": "Meta difusa y meta clara",
        "abierta": true,
        "contenido": [
          {
            "lista": [
              "**Difusa:** «Quiero mejorar mi front lever». No sabes cuándo llegaste.",
              "**Clara:** «Front lever full de 6 s, con la cadera alineada, antes del 31 de marzo»."
            ]
          }
        ]
      },
      {
        "titulo": "Cómo armar la tuya",
        "contenido": [
          {
            "pasos": [
              "**Elemento:** uno principal y hasta dos secundarios.",
              "**Número:** segundos, reps o kilos.",
              "**Estándar:** qué cuenta como válido.",
              "**Fecha:** entre 8 y 14 semanas suele ser razonable.",
              "**Proceso:** 2 o 3 cosas que harás cada semana para llegar."
            ]
          },
          "**Plantilla para copiar**",
          {
            "cita": "Quiero lograr **[elemento]** de **[número]**, contando solo **[estándar]**, antes del **[fecha]**. Hoy estoy en **[tu T0]**. Cada semana voy a **[proceso]**."
          }
        ]
      },
      {
        "titulo": "Tres ejemplos",
        "contenido": [
          {
            "lista": [
              "**Skill:** «Handstand libre de 20 s, sin caminar con las manos, antes del 30 de abril. Hoy estoy en 8 s. Cada semana practico 4 días, 10 minutos».",
              "**Repeticiones:** «15 dominadas seguidas, desde brazos estirados y con el mentón sobre la barra, antes del 15 de mayo. Hoy hago 10. Cada semana hago 2 sesiones de tirón, sin llegar al fallo».",
              "**Lastre:** «Una dominada con 30 kg extra, sin impulso, antes del 30 de junio. Hoy levanto 20 kg. Cada semana hago un día pesado y uno liviano»."
            ]
          }
        ]
      },
      {
        "titulo": "De la meta al día a día: un ejemplo completo",
        "contenido": [
          "Meta: pasar de 4 a 6 s de front lever full en 12 semanas.",
          {
            "tabla": {
              "cab": ["Etapa", "Qué haces", "Qué revisas"],
              "filas": [
                ["Semana 0", "Test inicial (T0): 4 s", "Grabas de lado, a la altura del cuerpo"],
                ["Semanas 1 a 4", "Más series de half, 5 × 5 s", "¿Cumpliste 3 sesiones por semana?"],
                ["Semana 5", "Test (T1): 4,5 s", "Va bien: sigues igual"],
                ["Semanas 6 a 9", "Full en holds de 2 a 3 s", "¿La cadera se mantiene alineada?"],
                ["Semana 10", "Test (T2): 5 s", "Falta 1 s: no agregas ejercicios"],
                ["Semanas 11 y 12", "Menos series, más descanso", "Test final (T3)"]
              ]
            }
          },
          "Si llegas a 5,5 s, no fracasaste: subiste 1,5 s. Ese es tu nuevo T0."
        ]
      },
      {
        "titulo": "Por qué máximo 3",
        "contenido": [
          "Cada meta pide series, descanso y energía. Con muchas a la vez, el avance se reparte y cuesta notarlo. El número 3 es un criterio práctico de esta app, no un límite científico."
        ]
      },
      {
        "titulo": "Mide siempre igual",
        "contenido": [
          {
            "lista": [
              "Mismo calentamiento, mismo lugar y mismo ángulo de cámara.",
              "Un test cada 4 a 6 semanas, no en cada sesión.",
              "Deja de contar cuando se pierde el estándar."
            ]
          }
        ]
      },
      {
        "titulo": "Cuándo usarlo y cuándo no",
        "contenido": [
          "**Sirve** si ya entrenas y sientes que haces de todo un poco. **Déjalo para después** si estás volviendo de una lesión o recién partiendo: ahí la mejor meta es de proceso, como entrenar 3 días por semana durante un mes. Si tienes dolor, la meta espera: para y consulta a un profesional de la salud."
        ]
      },
      {
        "titulo": "Errores comunes",
        "contenido": [
          {
            "lista": [
              "Cambiar de meta cada dos semanas.",
              "Contar segundos con la técnica perdida.",
              "Poner una fecha sin saber tu punto de partida.",
              "Compararte con otro y no con tu T0."
            ]
          }
        ]
      },
      {
        "titulo": "Preguntas frecuentes",
        "contenido": [
          {
            "preguntas": [
              ["¿Y si no llego a la fecha?", "Muévela o baja el número. Mira primero si cumpliste el proceso."],
              ["¿Puedo cambiar de meta?", "Sí, idealmente después de un test y no por un mal día."],
              ["¿Cuánto debería mejorar?", "Depende de tu nivel, tu constancia y el elemento. Nadie puede prometerte un número."]
            ]
          }
        ]
      },
      {
        "titulo": "Conéctalo con tu plan",
        "abierta": true,
        "contenido": ["Tus metas están en tu ficha, donde puedes elegir hasta 3. En Progreso cada test aparece como T0, T1, T2, para ver si avanzas."]
      }
    ]
  },
  {
    "id": "flexibilidad",
    "titulo": "Flexibilidad",
    "resumen": "Cuándo y cómo trabajarla",
    "bajada": "Rango de movimiento que puedes usar y controlar.",
    "simple": "Movimientos dinámicos antes de entrenar. Estiramientos largos después o en otro momento.",
    "fuentes": "ACSM, Garber y otros (2011), *Medicine & Science in Sports & Exercise* 43(7), [DOI](https://doi.org/10.1249/MSS.0b013e318213fefb) · Kay y Blazevich (2012), misma revista, 44(1), [DOI](https://doi.org/10.1249/MSS.0b013e318225cb27) · Behm y otros (2016), *Applied Physiology, Nutrition, and Metabolism* 41(1), [DOI](https://doi.org/10.1139/apnm-2015-0235) · Chaabene y otros (2019), *Frontiers in Physiology* 10, [DOI](https://doi.org/10.3389/fphys.2019.01468). Consultadas en PubMed. Las zonas por elemento, las rutinas y el ejemplo son experiencia de entrenadores.",
    "boton": {
      "texto": "Ver ejercicios de Movilidad",
      "ir": "movilidad"
    },
    "secciones": [
      {
        "titulo": "Qué es",
        "abierta": true,
        "contenido": [
          {
            "lista": [
              "**Flexibilidad (pasiva):** hasta dónde llega la articulación con ayuda. Por ejemplo, un pliegue hacia adelante empujándote con las manos.",
              "**Movilidad (activa):** hasta dónde llegas con tu propia fuerza. Por ejemplo, levantar las piernas en un L-sit."
            ]
          },
          "Un estiramiento **estático** se mantiene quieto. Uno **dinámico** entra y sale del rango con movimiento."
        ]
      },
      {
        "titulo": "Por qué funciona",
        "abierta": true,
        "contenido": [
          "Al estirar seguido, toleras mejor la sensación de tirantez y el músculo ofrece menos resistencia. El efecto de una sola sesión suele durar menos de 30 minutos, así que el cambio de verdad viene de repetirlo por semanas.",
          "En calistenia importa porque, si falta rango, el cuerpo compensa. Un handstand con hombros cerrados termina en espalda arqueada."
        ]
      },
      {
        "titulo": "Qué trabajar según tu elemento",
        "contenido": [
          {
            "tabla": {
              "cab": ["Elemento", "Zona principal", "Ejercicios de Movilidad"],
              "filas": [
                ["Handstand", "Hombros y muñecas", "Brazos sobre la cabeza en la pared · Apoyo adelante en cuadrupedia"],
                ["Planche", "Muñecas y escápulas", "Apoyo con dedos hacia atrás · Flexión escapular"],
                ["L-sit", "Isquios y compresión", "Pliegue hacia adelante sentado · Elevación de piernas sentado"],
                ["Front lever", "Hombros y escápulas", "Colgado pasivo en barra · Flexión escapular"]
              ]
            }
          },
          "Los **isquios** son los músculos de atrás del muslo. **Compresión** es la fuerza para acercar las piernas al tronco."
        ]
      },
      {
        "titulo": "Cómo aplicarlo paso a paso",
        "contenido": [
          {
            "pasos": [
              "Elige una o dos zonas según tu elemento.",
              "Mide tu punto de partida: una foto de lado, siempre igual.",
              "Estira esa zona 2 o 3 días por semana, o más si te recuperas bien.",
              "Aguanta 10 a 30 s cada vez, hasta sumar 60 s por músculo.",
              "Termina con unas reps que usen el rango nuevo."
            ]
          }
        ]
      },
      {
        "titulo": "Antes de entrenar: unos 6 minutos",
        "contenido": [
          {
            "pasos": [
              "Trote suave o saltos: 2 min.",
              "Círculos de muñecas con carga suave: 8 por lado.",
              "Dislocaciones con banda: 10.",
              "Flexión escapular: 10.",
              "Balanceo de piernas: 10 por lado.",
              "Una versión fácil de tu elemento: 2 series cortas."
            ]
          }
        ]
      },
      {
        "titulo": "Después de entrenar: unos 8 minutos",
        "contenido": [
          {
            "pasos": [
              "Brazos sobre la cabeza en la pared: 2 × 30 s.",
              "Pliegue hacia adelante sentado: 2 × 30 s.",
              "Zancada con cadera abajo: 2 × 30 s por lado.",
              "Mariposa: 2 × 30 s.",
              "Elevación de piernas sentado: 2 × 6."
            ]
          },
          "Busca una tirantez leve, nunca dolor."
        ]
      },
      {
        "titulo": "Ejemplo: 6 semanas para tu L-sit",
        "contenido": [
          "Partida: en el pliegue sentado te faltan 10 cm para tocarte los pies.",
          {
            "tabla": {
              "cab": ["Semanas", "Días", "Pliegue sentado", "Elevación de piernas"],
              "filas": [
                ["1 y 2", "3", "2 × 30 s", "2 × 6"],
                ["3 y 4", "3", "3 × 30 s", "3 × 6"],
                ["5 y 6", "4", "3 × 30 s", "3 × 8"]
              ]
            }
          },
          "Al final repites la foto. Si no cambió, revisa la constancia antes de estirar más fuerte. Si llegas más lejos pero el L-sit sigue igual, lo que falta es fuerza de compresión."
        ]
      },
      {
        "titulo": "¿Estirar quita fuerza?",
        "contenido": [
          "Depende de cuánto. Los estáticos cortos, de menos de 60 s por músculo y dentro de un calentamiento completo, casi no la cambian: cerca de 1 a 2 %. Los de más de 60 s la bajan más, alrededor de 4 a 7 %, por un rato. Por eso los largos van después."
        ]
      },
      {
        "titulo": "Cuándo usarlo y cuándo no",
        "contenido": [
          "**Sirve** si tu elemento pide un rango que no tienes o si compensas con la espalda. **No hace falta** perseguir más rango si ya te alcanza: ahí rinde más la fuerza. **No estires** una zona lesionada para «soltarla». Si hay dolor punzante, hormigueo o adormecimiento, para y consulta a un profesional de la salud."
        ]
      },
      {
        "titulo": "Errores comunes",
        "contenido": [
          {
            "lista": [
              "Rebotar en frío.",
              "Aguantar la respiración.",
              "Estirar mucho un día y nada el resto del mes.",
              "Esperar cambios en una semana.",
              "Ganar rango y no usarlo con fuerza."
            ]
          }
        ]
      },
      {
        "titulo": "Preguntas frecuentes",
        "contenido": [
          {
            "preguntas": [
              [
                "¿Estirar evita lesiones?",
                "La evidencia no es clara. Una revisión no encontró efecto en el total de lesiones; otra sugiere que podría ayudar con las musculares. No lo tomes como un seguro."
              ],
              ["¿Estirar quita el dolor muscular?", "No cuentes con eso. Hazlo por el rango."],
              ["¿Puedo hacerlo todos los días?", "Sí, si es suave y no amaneces más adolorido."]
            ]
          }
        ]
      },
      {
        "titulo": "Conéctalo con tu plan",
        "abierta": true,
        "contenido": ["Haz la rutina de antes junto con el calentamiento de tu sesión. Deja los estiramientos largos para el final o para tus días de descanso."]
      }
    ]
  }
];
