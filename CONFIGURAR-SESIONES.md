# Sesiones persistentes en Vercel

El backend usa Spring Session JDBC para guardar las sesiones de acceso en PostgreSQL/Supabase. Así una sesión no depende de la memoria temporal de una instancia de Vercel.

## Antes del primer despliegue con este cambio

1. Abre el proyecto correcto en Supabase.
2. Ve a **SQL Editor** y crea una consulta nueva.
3. Copia y ejecuta el contenido de `src/main/resources/db/spring-session-postgresql.sql` una sola vez.
4. Confirma que aparezcan las tablas `spring_session` y `spring_session_attributes`.
5. Sube los cambios del proyecto a GitHub y espera a que Vercel termine el despliegue.
6. Inicia sesión y navega entre el panel y sus secciones. Para comprobar persistencia, deja pasar unos minutos y vuelve a hacer una acción que consulte el backend.

El SQL solo crea tablas técnicas de sesión; no modifica las tablas de usuarios, productos, ofertas ni reservas. El tiempo máximo de inactividad de una sesión está configurado en 12 horas.

Si el SQL no se ejecuta o el despliegue falla al arrancar, no continúes intentando iniciar sesión: revisa el error de Supabase/Vercel antes de volver a publicar.
