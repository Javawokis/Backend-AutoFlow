<div align="center">

# ⚙️ AutoFlow — Backend API

**Plataforma web B2B y marketplace de servicios de automatización para WhatsApp Business**

*Proyecto integrador desarrollado en **Generation México (Cohorte 74)** por el equipo **Javawokis***

<br>

[![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-Hibernate-59666C?style=for-the-badge&logo=spring&logoColor=white)](https://spring.io/projects/spring-data-jpa)
[![MySQL](https://img.shields.io/badge/MySQL-Database-4479A1?style=for-the-badge&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![Gradle](https://img.shields.io/badge/Gradle-Build-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://gradle.org/)
[![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ_IDEA-IDE-000000?style=for-the-badge&logo=intellij-idea&logoColor=white)](https://www.jetbrains.com/idea/)
[![Postman](https://img.shields.io/badge/Postman-API_Testing-FF6C37?style=for-the-badge&logo=postman&logoColor=white)](https://www.postman.com/)
[![Git](https://img.shields.io/badge/Git-Version_Control-F05032?style=for-the-badge&logo=git&logoColor=white)](https://git-scm.com/)
[![GitHub](https://img.shields.io/badge/GitHub-Repository-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Javawokis)

<br>

🔗 **[Repositorio Principal / Frontend: Javawokis/AutoFlow](https://github.com/Javawokis/AutoFlow)**

</div>

---

## 🎯 Objetivo del Proyecto

Construir una API REST con **Spring Boot** y **Spring Data JPA** conectada a una base de datos relacional en **MySQL**, permitiendo administrar las entidades principales de **AutoFlow** (usuarios, productos y/o servicios) mediante operaciones **CRUD** de forma escalable, ordenada y lista para integrarse con el frontend.

---

## 📁 Estructura del Proyecto

```text
Backend-AutoFlow/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── org/generation/autoflow/
│   │   │       ├── controller/          # Controladores REST (Endpoints)
│   │   │       ├── model/               # Entidades JPA (Usuario, Producto, Servicio)
│   │   │       ├── repository/          # Interfaces JpaRepository y operaciones CRUD
│   │   │       └── service/             # Lógica de negocio
│   │   └── resources/
│   │       └── application.properties   # Configuración de conexión a MySQL
│   └── test/                            # Pruebas unitarias y de integración
├── build.gradle                         # Dependencias y configuración de Gradle
├── settings.gradle                      # Configuración del proyecto Gradle
└── README.md
```

---

## 🚀 Configuración e Instalación Local

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/Javawokis/Backend-AutoFlow.git
   cd Backend-AutoFlow
   ```

2. **Crear la base de datos en MySQL:**
   Asegúrate de contar con tu servidor MySQL activo y crea la base de datos correspondiente del proyecto.

3. **Configurar `application.properties`:**
   Edita `src/main/resources/application.properties` con tus datos locales:
   ```properties
   spring.application.name=Backend-AutoFlow
   spring.datasource.url=jdbc:mysql://localhost:3306/autoflow_db?useSSL=false&serverTimezone=UTC
   spring.datasource.username=tu_usuario
   spring.datasource.password=tu_contraseña
   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   ```

4. **Ejecutar el servidor:**
   Abre el proyecto en **IntelliJ IDEA**, espera a que Gradle sincronice las dependencias y ejecuta la clase principal (`BackendAutoFlowApplication.java`) o corre `./gradlew bootRun` desde la terminal.

---

## 👥 Equipo — Javawokis

<div align="center">

| Foto | Participante | Rol | GitHub |
| :---: | :--- | :--- | :--- |
| <img src="[https://github.com/erickainfante16.png](https://github.com/erickainfante16.png)" width="56" style="border-radius: 50%;" alt="Ericka Infante"/> | **Patsy Ericka Infante Martínez** | Full-Stack Developer<br>*(Repositorio y Operaciones CRUD)* | [@erickainfante16](https://github.com/erickainfante16) |
| <img src="https://github.com/cowboy-developer.png" width="56" style="border-radius: 50%;" alt="Kevin Aldaba"/> | **Kevin Enrique Aldaba Hernández** | Backend Developer<br>*(Operaciones CRUD y Lógica)* | [@cowboy-developer](https://github.com/cowboy-developer) |
| <img src="https://github.com/marcovazpro-coder.png" width="56" style="border-radius: 50%;" alt="Marco Vázquez"/> | **Marco Vázquez** | Backend Developer<br>*(Spring Initializr y Estructura Base)* | [@marcovazpro-coder](https://github.com/marcovazpro-coder) |
| <img src="[https://github.com/Ferch254.png](https://github.com/Ferch254.png)" width="56" style="border-radius: 50%;" alt="María Fernanda García"/> | **María Fernanda García** | Full-Stack Developer<br>*(Modelos y Entidades JPA)* | [@Ferch254](https://github.com/Ferch254) |
| <img src="https://github.com/robleluna.png" width="56" style="border-radius: 50%;" alt="María del Roble Luna"/> | **María del Roble Luna** | Scrum Master<br>*(Facilitación Ágil y Config. BD)* | [@robleluna](https://github.com/robleluna) |
| <img src="https://github.com/isaiColors.png" width="56" style="border-radius: 50%;" alt="Yhibran Isaí Coria"/> | **Yhibran Isaí Coria** | Frontend Lead<br>*(Integración y Arquitectura UI)* | [@isaiColors](https://github.com/isaiColors) |

</div>
