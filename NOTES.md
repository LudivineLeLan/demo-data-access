## Question 2 : Combien de dépendances concernent JDBC ? Combien concernent l'**API**
JDBC (`java.sql`) ?
JDBC : 2 (Maria DB et Hikari)
API : 0 


## Question 7 : DriverManager vs pool

**Prédiction (avant de lancer) :** avec `Db.dataSource().getConnection()`, `cnx.getClass().getName()`
affichera une autre classe que `org.mariadb.jdbc.Connection`, une classe fournie par le pool (Hikari).
Avec un pool, `close()` doit rendre la connexion pour qu'elle soit réutilisée, et non la
fermer. Le pool doit donc me prêter un objet qui enveloppe la vraie connexion.