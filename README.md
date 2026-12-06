# Lab 12: Бохь түгээгч машины FSM

## Орчны хувилбарууд

`java -version` командын гаралт:

```text
openjdk version "17.0.21.0.2" 2026-10-22 LTS
OpenJDK Runtime Environment Microsoft-15779939 (build 17.0.21.0.2+1-LTS)
OpenJDK 64-Bit Server VM Microsoft-15779939 (build 17.0.21.0.2+1-LTS, mixed mode, sharing)
```

`mvn -version` командын гаралт:

```text
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: C:\apache-maven-3.9.16
Java version: 17.0.21.0.2, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

**Оюутан:** Anar Batbold
**Оюутны код:** B170910823

## Залруулгын түүх

Анх нийтэлсэн Starter-ээс D2 хүртэлх коммитууд хэвээр хадгалагдсан. Багшийн
саналын дагуу хийсэн залруулга болон дахин үүсгэсэн нотолгоонуудыг дараагийн
коммитуудаар бүртгэсэн; өмнөх коммитуудыг өөрчлөөгүй.

## Загвар

Машин дараах 3 төлөвтэй:

- `IDLE`: зоос хийгдээгүй; дор хаяж нэг бохь байна.
- `READY`: зоос хийгдсэн бөгөөд дор хаяж нэг бохь байна.
- `SOLD_OUT`: бохь байхгүй бөгөөд зоос хийгдээгүй.

Байгуулагч нь эхлэх 2 замын аль нэгийг сонгоно: эхний бохьны тоо 0 бол
`SOLD_OUT`, эерэг бол `IDLE` төлөвөөс эхэлнэ.

Загварын инвариантууд:

- **I1:** `gumballs >= 0`
- **I2:** `state == SOLD_OUT` үед бөгөөд зөвхөн тэр үед `gumballs == 0`
- **I3:** `hasCoin == true` үед бөгөөд зөвхөн тэр үед `state == READY`

### Төлөвийн диаграм

```mermaid
stateDiagram-v2
    [*] --> SOLD_OUT: initialGumballs == 0
    [*] --> IDLE: initialGumballs > 0

    IDLE --> READY: insertCoin / accept coin, hasCoin = true
    IDLE --> IDLE: ejectCoin / ignored, no effect
    IDLE --> IDLE: turnCrank / ignored, no effect
    IDLE --> IDLE: refill(n > 0) / gumballs += n
    IDLE --> IDLE: refill(n <= 0) / ignored, no effect

    READY --> READY: insertCoin / return extra coin, no state change
    READY --> IDLE: ejectCoin / return held coin, hasCoin = false
    READY --> IDLE: turnCrank [gumballs > 1] / dispense, decrement, clear coin
    READY --> SOLD_OUT: turnCrank [gumballs == 1] / dispense, decrement to zero
    READY --> READY: refill(n > 0) / gumballs += n
    READY --> READY: refill(n <= 0) / ignored, no effect

    SOLD_OUT --> SOLD_OUT: insertCoin / return coin, no state change
    SOLD_OUT --> SOLD_OUT: ejectCoin / ignored, no effect
    SOLD_OUT --> SOLD_OUT: turnCrank / ignored, no effect
    SOLD_OUT --> IDLE: refill(n > 0) / gumballs += n
    SOLD_OUT --> SOLD_OUT: refill(n <= 0) / ignored, no effect
```

Диаграммд төлөв тус бүрийн бүх шилжилт, үүнд үл тоомсорлох үйлдлүүд болон
өөртөө буцах `refill` шилжилтүүд багтсан. Эерэг утгатай `refill`-ийн төлөв
тус бүрийн шилжилт болон бусад шилжилт бүр тусдаа тестийн аргатай.

## Шилжилтийн тестүүд

`GumballMachineTransitionTest` нь загварын төлөв тус бүрд хамаарах 14
шилжилтийн ангилал бүрд тусдаа тесттэй бөгөөд байгуулагчийн 2 эхлэх замыг мөн
тус тусад нь шалгана. Тест бүр өөрийн машин үүсгэж, зөвхөн тухайн шилжилтийн
өмнөх нөхцөлийг бүрдүүлнэ.

| № | Шилжилт | Тестийн арга |
|---:|---|---|
| 1 | `IDLE + insertCoin -> READY` | `idleInsertCoinTransitionsToReady` |
| 2 | `IDLE + ejectCoin -> IDLE` (үл тоомсорлоно) | `idleEjectCoinIsIgnored` |
| 3 | `IDLE + turnCrank -> IDLE` (үл тоомсорлоно) | `idleTurnCrankIsIgnored` |
| 4 | `READY + insertCoin -> READY` (илүү зоосыг буцаана) | `readyInsertCoinReturnsExtraCoin` |
| 5 | `READY + ejectCoin -> IDLE` | `readyEjectCoinReturnsCoinToIdle` |
| 6 | `READY + turnCrank [gumballs > 1] -> IDLE` | `readyTurnCrankWithGumballsRemainingReturnsToIdle` |
| 7 | `READY + turnCrank [gumballs == 1] -> SOLD_OUT` | `readyTurnCrankWithLastGumballEntersSoldOut` |
| 8 | `SOLD_OUT + insertCoin -> SOLD_OUT` (зоосыг буцаана) | `soldOutInsertCoinIsIgnored` |
| 9 | `SOLD_OUT + ejectCoin -> SOLD_OUT` (үл тоомсорлоно) | `soldOutEjectCoinIsIgnored` |
| 10 | `SOLD_OUT + turnCrank -> SOLD_OUT` (үл тоомсорлоно) | `soldOutTurnCrankIsIgnored` |
| 11 | `IDLE + refill(n > 0) -> IDLE` | `idlePositiveRefillAddsGumballsAndRemainsIdle` |
| 12 | `READY + refill(n > 0) -> READY` | `readyPositiveRefillAddsGumballsAndRemainsReady` |
| 13 | `SOLD_OUT + refill(n > 0) -> IDLE` | `positiveRefillMovesSoldOutToIdle` |
| 14 | Аль ч төлөв `+ refill(n <= 0)` (үл тоомсорлоно) | `nonPositiveRefillIsIgnoredInEveryState` |

`initialZeroGumballsStartsSoldOut` болон
`initialPositiveGumballsStartsIdle` гэсэн нэмэлт 2 тест эхлэх хоёр замыг
шалгана.

Шилжилтийн хамрах хүрээ нь сонгосон оролтуудаар хүснэгтэд жагсаасан
шилжилтүүдийг ажиллуулж шалгасныг харуулна. Гэхдээ энэ нь боломжит бүх үйл явдлын
дараалал зөв, хүрч болох бүх төлөвт инвариантууд хангагдсан, эсвэл туршаагүй
өгөгдлийн утга болон үйлдлийн дарааллууд аюулгүй гэдгийг батлахгүй.

### B үеийн ажиллуулалт

Зөвхөн шилжилтийн тестүүдийг ажиллуулахад **16 тест, 0 уналт, 0 алдаа,
0 алгасалттай** дууссан.
Консолын бүтэн гаралтыг `results/mvn-test-B.txt` файлд хадгалсан.

## Хязгаартай инвариант шалгагч

`ExplorerTest` нь анхны тоонууд `[0, 1, 3]` тус бүрд `[insertCoin, ejectCoin,
turnCrank, refill(2)]` үйл явдлын цагаан толгойгоор 0-ээс 5 хүртэлх урттай
бүх дарааллыг бүрэн шалгана. Хоосон дарааллыг оролцуулан дараалал бүрийн дараа
I1, I2, I3-ыг шалгана. Гүнээр давтах шалгалт нь урт дарааллыг шалгахаас өмнө
богино бүх дарааллыг шалгадаг. Зөрчил олдсон ч бүх дарааллыг үргэлжлүүлэн
шалгаж, хамгийн бага гүн дэх эхний эсрэг жишээг хадгална.

Шалгагч бүрэн судалгааны дүн болон хамгийн богино эсрэг жишээг хэвлэсний дараа
зөрчилтэй гүйцэтгэлийн тоо 0 байхыг assert хийнэ. Зориудаар алдаатай Starter
хэрэгжүүлэлт дээр **4095 гүйцэтгэл**, түүний дотор хоосон 3 замыг шалгаж,
**196 зөрчилтэй гүйцэтгэл**, **196 инвариантын зөрчил** илрүүлсэн бөгөөд JUnit
тест `BUILD FAILURE` үр дүнтэй унасан. Хамгийн богино эсрэг жишээний урт 2:

1. Нэг бохьтой эхэлнэ: `IDLE`, `hasCoin == false`.
2. `insertCoin` үйлдэл `READY` төлөвт шилжүүлж, `hasCoin == true` болгоно.
3. `turnCrank` сүүлийн бохийг гаргаж, төлөвийг `SOLD_OUT` болгох боловч
   Starter хэрэгжүүлэлт `hasCoin == true` утгыг хэвээр үлдээнэ.

Эцсийн төлөвт `gumballs == 0` тул I1 ба I2 хангагдана. Харин машин `READY`
төлөвт байхаа больсон ч `hasCoin` true хэвээр байгаа учир I3 зөрчигдөнө. Бүрэн
Maven гаралт, шалгагчийн үр дүнгийн хамт `results/checker-bug.txt` файлд
хадгалагдсан.

Энэ нь хязгаартай хүрээнд цуглуулсан нотолгоо бөгөөд боломжит бүх гүйцэтгэлийн
баталгаа биш. Шалгагч зөвхөн сонгосон 3 эхлэх тоо, тогтмол `refill(2)` бүхий 4
үйл явдлын цагаан толгой, 5-аас ихгүй урттай дарааллыг шалгана. Дурын refill
утга, бүхэл тооны хэтрэлт, зэрэгцээ ажиллагаа, эсвэл урт дараалал шаарддаг
зан төлөвийг хамрахгүй. Богино дараалал бүр мөн тусдаа шалгагддаг тул тайлагнасан
эсрэг жишээ сонгосон цагаан толгой болон хязгаарын хүрээндээ хамгийн богино нь
мөн.

## Регресс ба засвар

### D1: регресс тест

`GumballMachineRegressionTest.dispensingLastGumballClearsHeldCoin` нь хамгийн
богино эсрэг жишээг шууд давтан үүсгэнэ. Тусгайлан ажиллуулсан тест санаатайгаар
алдаатай буюу улаан үр дүнтэй: **1 тест, 1 уналт**. Учир нь сүүлийн бохийг гаргах
шилжилт `hasCoin`-ийг true хэвээр үлдээдэг. Бүрэн гаралт
`results/mvn-test-regression-red.txt` файлд хадгалагдсан.

### D2: засвар

Сүүлийн бохийг гаргах салаанд `SOLD_OUT` төлөвт орохоос өмнө `hasCoin`-ийг
цэвэрлэж, бусад шилжилтийг өөрчлөхгүйгээр I3-ын зөрчлийг зассан. Засварласан
шалгагч **4095 гүйцэтгэл** шалгаж, **0 зөрчилтэй гүйцэтгэл болон 0 инвариантын
зөрчил** тайлагнасан; гаралт нь `results/checker-clean.txt` файлд бий. Maven-ийн
бүрэн тест **18 тест, 0 уналт, 0 алдаа, 0 алгасалттай** дууссан бөгөөд гаралт нь
`results/mvn-test-final.txt` файлд хадгалагдсан.

## Дүгнэлт

Загварт суурилсан шилжилтийн тестүүд нь үйл явдал, хамгаалах нөхцөл, төлөвийн
өөрчлөлтийг тодорхойлдог тул үйлдэл бүрийг тусад нь ойлгож, давтан шалгахад
хялбар болгодог. Шилжилтийн хамрах хүрээ нь жагсаасан тохиолдлууд ажилласныг
харуулах боловч хүрч болох бүх төлөв болон үйл явдлын дараалалд инвариантууд
хангагдсаныг батлахгүй. Харин инвариант шалгалт нь I1–I3 зэрэг ерөнхий
шинжүүдийг олон үүсгэсэн гүйцэтгэл дээр шалгаснаар шилжилтийн тестүүд анзаараагүй
хуучирсан зоосны төлөвийг илрүүлсэн. Энэ шалгагч зөвхөн заасан эхлэх тоо,
үйл явдлын цагаан толгой, гүний хязгаарт бүх дарааллыг шалгасан тул цэвэр үр дүн
нь зөвхөн тухайн хязгаарт нотолгоо болохоос хязгааргүй хүрээний баталгаа биш.
TLA+ нь төлөвийн хувьсагч, үйлдэл, инвариантыг тодорхойлох албан ёсны
спецификацын хэл бөгөөд түүний хэрэгслүүд төлөвийн орон зайг судалж, эсрэг жишээ
гаргаж чадна. Энд ашигласан Java шалгагч нь тодорхой төлөвүүдийг ил шалгадаг
энгийн хэрэгсэл болохоос TLA+ спецификац эсвэл баталгаа биш. Иймээс шилжилтийн
тест, инвариант шалгалт, албан ёсны спецификац нь тус тус жишээ, хязгаартай
системчилсэн шинжийн шалгалт, илүү нарийн математик загвар гаргах замаар
бие биеэ нөхдөг.
