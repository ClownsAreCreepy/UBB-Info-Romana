1. Cum se configureaza baza de date:
    * Deschideti SQL Server Management Studio (SSMS) si conectati-va la instanta locala (ex:localhost\SQLEXPRESS)
    * Deschideti un nou tab de interogare (New Query)
    * Rulati script-ul SQL furnizat (Database.sql) impreuna cu proiectul. Acest script va crea baza de date Filme,
   tabelele necesare relatiilor 1:N (Directors, Movies) si M:N (Actors, MovieActor), si va insera niste date de test
    * Asigurati-va ca interogarile viitoare in SSMS sunt rulate folosind comanda **USE Filme** pentru a nu interoga
    baza de date master din greseala


2. Cum se configureaza conexiunea la baza de date:
   * In cadrul proiectului C#, deschideti fisierul **DatabaseManager.cs**
   * Verificati variabila connectionString. Aceasta trebuie sa reflecte instanta locala de SQL Server a dumneavoastra
   * Asigurati-va ca pachetul NuGet Microsoft.Data.SqlClient (sau System.Data.SqlClient) este instalat in proiect


3. Cum se ruleaza aplicatia:
   * Deschideti solutia proiectului (.sln) folosind JetBrains Rider (sau Visual Studio)
   * Verificati ca Target Framework-ul sa fie compatibil cu Windows Forms (ex: .NET 8.0 Windows)
   * Apasati butonul de "Run" (sau Shift + F10 in Rider)