# 0002 · API oficial de MercadoLibre

Fecha: 2026-12-14 · Estado: aceptada

## Contexto

Los precios de MercadoLibre se obtienen descargando y leyendo el HTML de cada publicación. Es frágil (MercadoLibre bloquea a los bots y cambia su HTML sin aviso) y sus condiciones de uso no permiten el scraping, algo poco presentable en un repositorio público. MercadoLibre ofrece una API oficial con los datos de cada publicación y su precio, que se usa con un token de aplicación.

## Decisión

- El adaptador de MercadoLibre consulta la API oficial con las credenciales de una aplicación registrada en su portal de desarrolladores, que llegan por variables de entorno y nunca se versionan.
- Se retira el scraper de HTML de MercadoLibre.
- Se mantiene el adaptador de `books.toscrape.com`, un sitio hecho para practicar scraping, como fuente de demostración que funciona sin credenciales.

## Consecuencias

- Seguir productos de MercadoLibre exige registrar una aplicación y configurar sus credenciales en cada entorno.
- El puerto `PriceScraperPort` no cambia: el cambio queda dentro de la infraestructura.
- Las pruebas del adaptador sustituyen la API con respuestas JSON guardadas, sin llamadas reales.
