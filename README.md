# UML материалдары — PlatonusSystem

Бұл папкада талап етілген негізгі UML диаграммаларының PNG кескіндері және оларды қайта құрастыруға арналған PlantUML бастапқы файлдары сақталған.

## Міндетті диаграммалар

| Диаграмма | PNG | PlantUML source | Қамтылған талап |
|---|---|---|---|
| Use Case | `images/usecase.png` | `source/usecase.puml` | 6 актор, 14 прецедент, актор–прецедент байланыстары |
| Class | `images/class.png` | `source/class.puml` | 8-ден көп класс, абстракт класс, 6 мұрагер, интерфейс, realization, association, dependency, multiplicity |
| Sequence | `images/sequence.png` | `source/sequence.puml` | Offline Attendance синхрондауының бір негізгі сценарийі, сәтті/қате тармақтары |

## Қосымша диаграммалар

`activity.png`, `state.png`, `userflow.png`, `database.png` — жобаның процестері мен деректер моделін түсіндіретін қосымша материалдар. Олардың бастапқы мәтіндері `source/` ішінде.

## Кодпен сәйкестік және шектеулер

- Sequence диаграммасындағы `addAttendance()`, `saveData()`, `syncData()`, `saveAttendance()`, `parseForm()`, `DatabaseConnection.getConnection()` атаулары `offline-attendance/index.html` және `AttendanceServer.java` файлдарымен сәйкестендірілген.
- Class диаграммасында `User` мұрагерлері, `GenericRepository` интерфейсі және `StudentRepository` іске асыруы көрсетілген.
- Қатысу/баға/сабақ байланыстары деректер моделінің логикалық және реляциялық байланыстарын көрсетеді. `Student` класында `groupName` String ретінде сақталады; `StudentGroup` объектісіне тікелей өріс жоқ.
- `RolePermissionService` рөл рұқсаттарын тексереді; толық аутентификация немесе барлық endpoint/DAO деңгейінде мәжбүрлі авторизация бар деп түсіндірілмейді.
- Use Case диаграммасындағы database maintenance және system status — IT рөлінің модельденген міндеттері; жеке мониторинг/әкімшілік UI толық іске асырылмаған.

## Қайта құрастыру

PlantUML бастапқы файлдарын PlantUML кеңейтімі бар VS Code, PlantUML сервері немесе PlantUML CLI арқылы PNG ретінде экспорттауға болады. PNG кескіндері осы архивтегі сәйкес диаграмма мазмұнын көрсету үшін қайта жаңартылды.
