# Platonus — университеттің оқу процесін басқару жүйесі

Java 17, Maven және SQLite негізіндегі оқу жобасы. Жоба студенттерді, оқытушыларды, топтарды, пәндерді, сабақ кестесін, бағаларды және қатысуды басқаруға арналған. Негізгі күрделі сценарийі — **QR-код немесе Platonus сервері қолжетімсіз болғанда сабаққа қатысуды жоғалтпай тіркеу және байланыс қалпына келгенде сервермен синхрондау**.

> Бұл оқу прототипі: нақты Platonus production серверіне қосылмайды және университеттің нақты деректерін қолданбайды. Offline attendance модулі демонстрациялық жергілікті Java серверімен жұмыс істейді.

## Мәселе және ұсынылған шешім

Сабақта QR-код ашылмауы, интернеттің үзілуі немесе Platonus қызметінің уақытша қолжетімсіз болуы салдарынан студенттің қатысуы тіркелмей қалуы мүмкін. Жоба осы жағдайға арналған қосымша offline attendance ағынын ұсынады: браузер қатысу жазбасын `localStorage` ішінде уақытша сақтайды; байланыс/сервер қайта қолжетімді болғанда жазбалар `POST /api/attendance` арқылы Java серверіне жіберіліп, SQLite дерекқорына жазылады. Негізгі оқу жүйесінің модульдері де сақталған.

## Технологиялар

| Технология | Қолданылуы |
|---|---|
| Java 17 | Негізгі бизнес логикасы, модельдер, сервистер |
| Maven | Жоба құрастыру, тәуелділіктер және тесттер |
| SQLite | Жергілікті деректер қоры |
| JDBC / PreparedStatement | SQL сұраулары және деректерге қол жеткізу |
| DAO | Әр дерек түріне арналған дерекқор операциялары |
| JUnit 5 | Автоматты тестілеу |
| HTML, CSS, JavaScript | Offline attendance веб-интерфейсі |
| Browser localStorage | Интернет/сервер үзілісінде pending қатысу жазбаларын уақытша сақтау |
| Java HttpServer | Жергілікті веб-сервер және `/api/attendance` endpoint |
| Git / GitHub Actions | Нұсқаларды басқару және Maven CI |

## Іске қосу

Қажет: **JDK 17** және Maven. Жобаның барлық `.java` бастапқы кодтары Java 17 үйлесімділігімен компиляцияланады (`maven.compiler.release/source/target = 17`). Java 18+ мүмкіндіктеріне тәуелділік қолданылмайды.

**1. Тесттерді орындау**
```bash
mvn clean verify
```

**2. Негізгі консольдік қосымшаны іске қосу**
```bash
mvn exec:java -Dexec.mainClass="kz.platonus.App"
```

**3. Offline attendance веб-модулін іске қосу**
```bash
mvn exec:java -Dexec.mainClass="kz.platonus.web.AttendanceServer"
```
Сервер жұмыс істеп тұрған терминалды жаппаңыз. Браузерден `http://localhost:8080` ашыңыз. Бұл — жергілікті адрес; сервер компьютерде іске қосулы болуы керек.

## Негізгі функциялар

- Студенттер, оқытушылар, оқу топтары және пәндер үшін CRUD операциялары.
- Сабақтарды құру және сабаққа қатысу статусын тіркеу.
- Бағаларды енгізу, өзгерту, орташа балл және үлгерім статистикасын есептеу.
- Бағалар есебін CSV және JSON форматына экспорттау.
- Бағаларды бірнеше ағынмен өңдеу (multithreading).
- Сабақ кестесін greedy алгоритмімен автоматты орналастыру және оқытушы/топ/аудитория уақыттарының қақтығысын тексеру.
- QR/Platonus/интернет уақытша қолжетімсіз болғандағы offline attendance демонстрациясы және кейінгі синхрондау.

## Оқытушы талаптары: талап → орындалуы → негізгі файлдар

| Талап | Орындалуы | Негізгі файлдар |
|---|---|---|
| ООП: абстракция | `User` — ортақ қасиеттері бар абстракт класс; `getRole()` абстракт әдісі | `src/main/java/kz/platonus/model/User.java` |
| ООП: мұрагерлік | `Student`, `Teacher`, `Admin`, `DeanOfficeStaff`, `DepartmentHead`, `ITAdministrator` кластары `User` класынан мұра алады | `model/` ішіндегі алты рөл класы |
| ООП: полиморфизм | Алты рөл класы `getRole()` және `getInfo()` әдістерін қайта анықтайды | `model/` ішіндегі алты рөл класы |
| ООП: инкапсуляция | Модель өрістері private; оларға getter/setter арқылы қатынайды | `model/` ішіндегі модельдер |
| Enum | Қатысу статусы, алты пайдаланушы рөлі және жүйе рұқсаттары enum арқылы беріледі | `model/AttendanceStatus.java`, `model/UserRole.java`, `security/SystemPermission.java` |
| Интерфейс және Generics | `GenericRepository<T, ID>` CRUD келісімшартын анықтайды; `StudentRepository` іске асырады | `repository/GenericRepository.java`, `repository/StudentRepository.java` |
| List, Set, Map | Бағалар тізімі, қайталанбайтын әріптік бағалар жиыны, әріптік баға бойынша топталған Map | `service/GradeStatisticsService.java` |
| Stream API | Бағаларды filter/map/groupingBy арқылы сүзу, түрлендіру және топтау | `service/GradeStatisticsService.java` |
| SQLite + JDBC + DAO | Әр модульдің DAO класы SQL операцияларын орындайды | `dao/`, `database/DatabaseConnection.java` |
| Транзакция | Бірнеше дерекқор әрекетін бір транзакцияға біріктіру, қате болса rollback | `database/TransactionManager.java` |
| CSV / JSON файлдары | Бағалар есебін екі форматқа экспорттау | `export/GradeCSVExporter.java`, `export/GradeJSONExporter.java` |
| Көпағындылық | Баға есебін ExecutorService арқылы асинхронды task ретінде орындау (бір есеп — бір Callable task; деректерді бірнеше бөлікке бөліп параллель есептеу іске асырылмаған) | `concurrency/GradeConcurrencyService.java`, `concurrency/GradeProcessingTask.java` |
| Күрделі бөлік: кесте генерациясы | Бос уақыт слоттарын таңдап, қақтығыстарды тексеру арқылы сабақтарды орналастыру | `schedule/ScheduleGenerator.java`, `schedule/ScheduleConflictService.java` |
| Күрделі бөлік: offline қатысу | Браузерде pending жазбаларды сақтау және Java endpoint-ке синхрондау | `offline-attendance/index.html`, `web/AttendanceServer.java` |
| Рөлдік құқықтар (RBAC) | Алты рөлге арналған рұқсаттар тексеріледі; консольдік демонстрациясы бар | `security/RolePermissionService.java`, `AuthorizationMenu.java` |
| Тестілеу | JUnit 5 тесттері модельдер, DAO, сервис, экспорт, кесте, дерекқор және RBAC модульдерін тексереді | `src/test/java/` |
| GitHub CI | Push және Pull Request кезінде Maven workflow іске қосылады | `.github/workflows/maven.yml` |

## Командалар — қайда орындалады — нәтиже

| Команда | Қайда? | Нәтиже |
|---|---|---|
| `mvn clean verify` | Жоба түбіріндегі VS Code терминалы | Тазарту, компиляция, JUnit тесттері және Maven verify кезеңі |
| `mvn exec:java -Dexec.mainClass="kz.platonus.App"` | Жоба түбіріндегі терминал | Негізгі консольдік Platonus қосымшасы іске қосылады |
| `mvn exec:java -Dexec.mainClass="kz.platonus.web.AttendanceServer"` | Жоба түбіріндегі терминал | Offline attendance сервері `localhost:8080` адресінде іске қосылады |
| `git switch -c feature/<name>` | Жоба түбіріндегі терминал | Жаңа feature тармағы |
| `git add .` | Жоба түбіріндегі терминал | Өзгертілген файлдарды commit-ке дайындау |
| `git commit -m "Describe change"` | Жоба түбіріндегі терминал | Жергілікті commit |
| `git push -u origin feature/<name>` | Жоба түбіріндегі терминал | Тармақты GitHub-қа жіберу; содан кейін Pull Request ашылады |

## Рөлдер және шектеулер

Алты рөл: Student, Teacher, Administrator, Dean Office Staff, Department Head, IT Administrator. Рұқсат саясаты `RolePermissionService` ішінде орталықтандырылған. `AuthorizationMenu` — рөлді таңдап, әрекетке рұқсат бар-жоғын тексеретін демонстрация. Бұл толық аутентификация емес және барлық дерекқор/API операцияларына access guard орнатылды дегенді білдірмейді. Use Case диаграммасындағы студенттің жеке кабинет функциялары және IT әкімшісінің жүйе мәртебесін қарауы рөлдік сценарий ретінде модельденген; толық жеке интерфейстері әлі жоқ.

## Жоба құрылымы

```text
PlatonusSystem/
├── .github/
│   └── workflows/maven.yml
├── data/exports/                 # Экспорт файлдары (жергілікті)
├── docs/
│   ├── research.md               # Зерттеу және талаптар
│   └── uml/
│       ├── images/               # PNG диаграммалар
│       ├── source/               # PlantUML бастапқы файлдары
│       └── database-schema.md
├── offline-attendance/
│   └── index.html                # Offline қатысу веб-интерфейсі
├── src/
│   ├── main/java/kz/platonus/
│   │   ├── model/                # User және алты пайдаланушы рөлі, enum
│   │   ├── security/             # RBAC permission және RolePermissionService
│   │   ├── dao/                  # JDBC DAO қабаты
│   │   ├── database/             # Қосылым, кестелер, бастапқы SeedData, транзакция
│   │   ├── repository/           # GenericRepository және StudentRepository
│   │   ├── service/              # Қатысу, баға және статистика сервистері
│   │   ├── schedule/             # Кесте генерациясы және қақтығыс тексеру
│   │   ├── concurrency/          # Көпағынды өңдеу
│   │   ├── export/               # CSV және JSON экспорт
│   │   ├── AuthorizationMenu.java # Рөл құқықтарын тексеру мәзірі
│   │   └── web/AttendanceServer.java
│   └── test/java/                # JUnit 5 тесттері
├── .gitignore
├── pom.xml
├── README.md
└── RESEARCH.md
```

## UML диаграммалары

Жобада дәл 7 негізгі UML диаграммасы бар. PNG — дайын көрсету нұсқасы; `docs/uml/source/*.puml` файлдары диаграммаларды кейін өңдеу/қайта генерациялау үшін сақталған бастапқы мәтіндер.

- [Use Case](docs/uml/images/usecase.png)
- [Class](docs/uml/images/class.png)
- [Sequence](docs/uml/images/sequence.png)
- [Activity](docs/uml/images/activity.png)
- [State](docs/uml/images/state.png)
- [User Flow](docs/uml/images/userflow.png)
- [Database ER Diagram](docs/uml/images/database.png)
- [Database schema details](docs/uml/database-schema.md)

## Дерекқор

SQLite дерекқоры `platonus.db` файлы ретінде жергілікті түрде жасалады. `DatabaseInitializer` 9 кестені құрады. Одан кейін `SeedData` бастапқы демонстрациялық деректерді қауіпсіз түрде қосады: 4 оқу тобы (әрқайсысында 15 студент, барлығы 60), 5 оқытушы, 7 пән, 7 сабақ және 60 үлгі баға. `INSERT OR IGNORE` қолданылғандықтан, қосымшаны қайта іске қосқанда бастапқы жазбалар қайталанбайды. Дерекқор файлы `platonus.db` бірінші іске қосқанда автоматты жасалады және `.gitignore` арқылы Git-ке жіберілмейді.

## Скриншоттар

Нақты интерфейс скриншоттары `docs/screenshots/` бумасына қосылғаннан кейін осы бөлімге енгізіледі. Скриншотсыз немесе іске қосылмаған функцияны дайын деп көрсетпеңіз.

## Тестілеу туралы ескерту

Тесттердің нақты саны мен нәтижесін өз ортаңызда `mvn clean verify` командасының соңғы қорытындысынан алыңыз. Бұл архивті дайындау ортасында Maven іске қосылмағандықтан, осы ZIP үшін жаңа build нәтижесі расталған жоқ.


## UML материалдары

Негізгі UML диаграммаларының PNG және PlantUML бастапқы файлдары: [`docs/uml/README.md`](docs/uml/README.md).


### Custom exception handling
The project defines `StudentNotFoundException` in
`src/main/java/kz/platonus/exception/`. `StudentDAO.findByIdOrThrow(id)`
throws this exception when a requested student does not exist. `StudentMenu`
catches it separately in search, update, and delete operations and displays
a clear message to the user.


## Demo database relationships

The demo database is initialized with linked records:

- 4 student groups (`CS-21`, `CS-22`, `IT-23`, `SE-24`), 15 students in each group (60 total).
- 5 teachers, 7 courses and 7 scheduled lessons.
- Every student belongs to a valid student group.
- Every lesson references one existing course, teacher and student group.
- Attendance references both an existing student and lesson; seed attendance is created only for students belonging to that lesson's group.
- Grades reference an existing student and course; seed grades are created only for courses scheduled for that student's group.
- Unique constraints prevent duplicate attendance for a student/lesson and duplicate grades for a student/course.

On startup, `DemoDataVerifier` checks the required counts and relationship integrity and prints a summary. The sample timetable uses seven consecutive dates with no overlapping lesson times.
