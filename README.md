## 🍯 HoneyTokens

🎓 **Contexto Académico:** 
Este proyecto fue desarrollado como trabajo práctico integral para la materia Seguridad de la Información. Está diseñado como una prueba de concepto (PoC) funcional para entornos de desarrollo local y demostraciones educativas.

Un sistema distribuido para la generación, despliegue y monitoreo de HoneyTokens (trampas digitales). Su objetivo es actuar como un sistema de alerta temprana ante intrusiones, detectando y notificando accesos no autorizados a recursos sensibles mediante el uso de artefactos señuelo.

**🧠 ¿Qué es un HoneyToken?**  
A diferencia de un Honeypot (que simula ser un servidor o red completa), un HoneyToken es un fragmento de información falsa (una URL, un archivo de Word confidencial, credenciales de base de datos) que se deja intencionalmente en un sistema. Nadie debería interactuar legítimamente con estos archivos. Si alguien lo hace, significa que el sistema ha sido comprometido, y el HoneyToken emite una alerta silenciosa.


**🏗️ Arquitectura del Sistema**  
El ecosistema está compuesto por dos microservicios comunicados entre sí, utilizando el Patrón Strategy para el manejo polimórfico de los distintos tipos de trampas:

- 🛡️ Server (Spring Boot): El motor de detección. Expone endpoints para registrar nuevos tokens y escucha pasivamente las activaciones. Implementa Pessimistic Locking en la base de datos para prevenir Race Conditions ante ataques de peticiones concurrentes (ej. rastreadores de antivirus o software ofimático) y utiliza hilos @Async para despachar alertas por email sin demorar la respuesta HTTP al atacante.

- 💻 CLI (Spring Shell): La herramienta operativa. Permite al administrador generar dinámicamente los artefactos físicos (Archivos DOCX, códigos QR, JSONs de credenciales, píxeles de rastreo) inyectados con los tokens únicos provistos por el servidor.

**✨ Features Principales**

- Múltiples Vectores de Trampa: Soporte para generar URLs, códigos QR, documentos Word ocultos, credenciales falsas y Web Images (Tracking Pixels).

- Captura de Telemetría: Al activarse, el servidor registra la dirección IP, el User-Agent, el Referer y el Timestamp del atacante.

- Notificaciones Asíncronas: Integración con SendGrid para enviar alertas críticas por correo electrónico en tiempo real.

- Despliegue Contenerizado: Orquestación completa mediante Docker Compose para levantar ambos entornos con un solo comando.

**🛠️ Tech Stack**

- Core: Java 21, Spring Boot 3
- Interfaces: Spring Shell (CLI), Spring Web (REST API)
- Persistencia: Spring Data JPA, Hibernate, H2 Database (In-Memory)
- Infraestructura: Docker, Docker Compose
- Notificaciones: SendGrid API


## 🎯 Catálogo de Trampas (Vectores de Ataque)

El sistema soporta la generación de distintos tipos de señuelos, cada uno diseñado para un escenario de intrusión específico:

* **📄 Word Document (`.docx`):** Se genera un documento con un nombre tentador (ej. `confidencial.docx`). Estructuralmente, un archivo `.docx` es un archivo comprimido (ZIP) que contiene descriptores XML. El sistema inyecta una relación externa (*External Relationship*) en estos XML apuntando a la URL del servidor bajo la apariencia de una imagen remota. Al abrir el archivo, MS Word lo descomprime e intenta renderizar el contenido, forzando una petición HTTP `GET` automática y silenciosa para "descargar" la imagen, exponiendo la IP del atacante sin necesidad de que este habilite macros o ejecute código.

* **🔑 Credenciales (JSON):** Archivos de configuración falsos (ej. `aws-secrets.json` o `database.json`) que se dejan estratégicamente en repositorios o servidores comprometidos. Contienen credenciales para un servicio ficticio donde la "contraseña" o "API Key" es, en realidad, el UUID único del token. Si un atacante roba el archivo e intenta realizar un *Fake Login* contra la URL señuelo (nuestro servidor) usando esas credenciales, el sistema extrae el UUID de la petición, asocia el ataque a la trampa correspondiente y dispara la alerta de intrusión.

* **📱 Código QR (`.png`):** Ideal para seguridad física o ingeniería social. Se puede imprimir y pegar en la oficina (ej. "Wi-Fi de Invitados") o adjuntar en un PDF corporativo. Al ser escaneado con un celular, dispara la alerta.

* **🖼️ Web Image (Tracking Image):** Una imagen real provista por el administrador (ej. un logo de la empresa o un diagrama de red) que se aloja en el servidor. El sistema genera una URL señuelo única apuntando a este archivo. Al embeber este enlace en un portal web interno falso, un documento de la intranet o un correo electrónico, cualquier intento de visualizar la imagen obliga al navegador del atacante a realizar una petición `GET` a nuestro servidor. El sistema intercepta la petición, dispara la alerta de intrusión silenciosamente y luego devuelve la imagen original, manteniendo la ilusión intacta para el intruso.

(La CLI permite inyectar este rastreador en cualquier imagen de tu computadora. Simplemente debes colocar tu imagen base en la carpeta compartida `./files` y seleccionarla directamente desde el comando.)

* **🔗 URL Simple:** Un enlace web camuflado que puede dejarse en el historial del navegador, en marcadores (bookmarks) o en archivos de texto plano.



**🚀 Quick Start (Docker Compose)**  
El entorno está preparado para ejecutarse localmente de forma aislada. Desde la raíz del repositorio, ejecuta:

```bash
docker compose up --build -d
```

Esto levantará la infraestructura:

- Server: Escuchando en `http://localhost:8081`
- CLI: Disponible en modo interactivo en tu terminal. (docker attach honeytokens-cli)

📁 Nota sobre archivos: Todos los artefactos generados por la CLI (DOCX, PNG, JSON) se guardarán automáticamente en la carpeta `./files`  en tu máquina host, gracias a los volúmenes configurados en Docker.

**⚙️ Configuración (.env)**  
Puedes personalizar el comportamiento creando un archivo `.env` en la raíz (no incluir en control de versiones):

```env
HONEYTOKENS_PUBLIC_BASE_URL=http://localhost:8081
SERVER_URL=http://localhost:8081
HONEYTOKENS_OUTPUT_DIR=files

# Opcional: Configuración para alertas por correo (en este caso  la api de sendgrid)
SENDGRID_KEY=tu_api_key_aqui
HONEYTOKENS_MAIL_FROM=alertas@tudominio.com
```

**🎮 Uso de la CLI**  
Una vez dentro de la terminal de Spring Shell, puedes generar trampas utilizando el comando `generate`. Todos los comandos requieren el parámetro `--mail` para asignar a quién notificar.

Ejemplos de uso:

```bash
# Generar un documento de Word trampa
generate word --mail admin@empresa.com --message "Alerta: Documento de salarios abierto"

# Generar credenciales JSON falsas
generate credentials --mail admin@empresa.com --message "Alerta: Intento de uso de credenciales AWS" --nameFile aws-secrets.json

# Generar un Tracking Pixel usando una imagen de tu carpeta ./files
generate webImage --mail admin@empresa.com --message "Alerta: Portal falso visitado" --image files/logo_empresa.png
```

## ⚠️ Limitaciones 

Al ser un proyecto de ámbito académico enfocado en la prueba de concepto (PoC), este sistema **no está listo para entornos de producción expuestos a Internet** sin modificaciones previas

### 1. Infraestructura y Red
* **Tráfico en Texto Plano (HTTP):** Actualmente el tráfico viaja sin cifrar. En producción, el servidor debe desplegarse detrás de un Reverse Proxy (ej. Nginx, Traefik) configurado con certificados SSL/TLS (HTTPS).
* **Single Point of Failure (SPOF):** La arquitectura actual levanta una única instancia del servidor en Docker. Para alta disponibilidad (HA), se requeriría orquestación (ej. Kubernetes) y un balanceador de carga.
* **Persistencia Volátil:** Se utiliza H2 en memoria por simplicidad de despliegue. En un entorno real, los eventos y configuraciones deben migrar a una base de datos relacional robusta (PostgreSQL/MySQL) y los logs de seguridad a un sistema SIEM (Elasticsearch/Splunk).

### 2. Seguridad Aplicativa y Control de Acceso
* **Falta de Autenticación y RBAC:** Los endpoints REST para la generación de tokens no poseen seguridad (JWT/OAuth2). Cualquier usuario con acceso a la red interna podría generar tokens ilimitados. Tampoco existe un panel de administración basado en roles (Role-Based Access Control).
* **Ausencia de Rate Limiting (Anti-DDoS):** Los endpoints no limitan la cantidad de peticiones por IP. Esto expone al sistema a ataques de denegación de servicio (DDoS), agotamiento de memoria o consumo total de la cuota de la API de SendGrid mediante spam automatizado.

### 3. Lógica de Evasión y Falsos Positivos
* **Ciclo de Vida de Tokens (Sin TTL):** Los tokens generados tienen un tiempo de vida infinito. En la industria, un señuelo debe tener un *Time To Live* (ej. 30 días) para evitar falsas alarmas generadas por sistemas legacy años después de su creación.
* **Filtrado de Falsos Positivos:** El sistema actual alerta sobre cualquier petición HTTP recibida. Faltan filtros heurísticos para descartar tráfico benigno automatizado (ej. Googlebot, escáneres de antivirus corporativos, pre-visualizadores de links en Slack/WhatsApp).
* **Fingerprinting del Servidor:** Spring Boot envía por defecto cabeceras HTTP que delatan la tecnología subyacente. Un atacante sofisticado podría identificar estas cabeceras o la estructura predecible de las URLs, deduciendo que se trata de un sistema de monitoreo (HoneyToken) y evadiendo la trampa.