# VS Code-та жобаны ашу және тексеру

## 1. Қажетті бағдарламалар
- JDK 17 немесе одан жоғары
- Apache Maven 3.8+
- Visual Studio Code
- VS Code кеңейтімі: Extension Pack for Java (ұсынылады)

## 2. Жобаны ашу
1. ZIP архивін толық шығарыңыз.
2. VS Code → File → Open Folder таңдаңыз.
3. Ішіндегі `pom.xml` орналасқан `PlatonusSystem` түбірлік бумасын ашыңыз.
4. Терминалды ашыңыз: Terminal → New Terminal.

## 3. Java және Maven нұсқасын тексеру
```bash
java -version
mvn -version
```

## 4. Барлық тесттерді орындау
```bash
mvn clean verify
```
Соңында `BUILD SUCCESS` шығуы керек. Тесттер саны мен нәтижесін `target/surefire-reports/` ішінен қараңыз.

## 5. Консольдік бағдарламаны іске қосу
```bash
mvn exec:java -Dexec.mainClass="kz.platonus.App"
```

## 6. Offline attendance демонстрациясы
Басқа терминалда:
```bash
mvn exec:java -Dexec.mainClass="kz.platonus.web.AttendanceServer"
```
Содан кейін браузерде `http://localhost:8080` ашыңыз.

## 7. Custom exception-ды тексеру
1. Консольдік мәзірден Student Management бөліміне кіріңіз.
2. Find student by ID таңдаңыз.
3. Дерекқорда жоқ ID енгізіңіз, мысалы `999999`.
4. `StudentNotFoundException` ұсталып, `Student with ID 999999 was not found.` хабарламасы шығуы керек.

## 8. Қорғауға арналған скриншоттар
Нақты іске қосылғаннан кейін мына скриншоттарды `docs/screenshots/` ішіне сақтаңыз:
- консольдік мәзір;
- студентті іздеу және `StudentNotFoundException` хабарламасы;
- CSV/JSON экспорт нәтижесі;
- `mvn clean verify` нәтижесіндегі `BUILD SUCCESS`;
- offline attendance беті (егер демонстрация жасалса).

Ескерту: скриншоттар алдын ала ойдан жасалмайды. Нақты VS Code/терминал нәтижесінен түсірілуі керек.
