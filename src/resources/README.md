# Speaker Order System

Java console application for placing customer orders for **speakers** with customisations.
Module: Semester One 5COSC018C - Object Oriented Programming, Coursework project

## 1. Chosen product type

**Speakers** in two categories:

- **Smart Speaker** (e.g. EchoPulse Mini): AI assistant, Bluetooth.
- **Party Speaker** (e.g. BoomBox Titan): bass boost, karaoke.

## 2. Main features

- View the speaker catalogue (only items in stock are shown).
- Create an order: choose speaker, quantity, customisations, delivery address and payment.
- **Customisations** (extra price per item), different for each speaker type.
- **Undo last customisation** while building an order (can be repeated step by step).
- A message with the updated item and price is shown after every customisation.
- **Payment imitation**: card (16-digit test number, only the last 4 digits are kept) or cash on delivery. No real payment is made.
- Review the order, then **Place the order** or **Cancel**.
- **Notifications** (Email and Telegram, simulated) when an order is placed or cancelled; they can be switched on/off.
- **Undo last order**: removes it from history and returns the stock.
- Order history and automatic stock control.
- Input validation: wrong input shows a message and never crashes the program.

## 3. Design patterns

| Type | Pattern | Classes |
|---|---|---|
| Creational | **Singleton** | `OrderHistory` |
| Structural | **Decorator** | `ICustomOrderPreferences`, `Speaker`, `SpeakerDecorator`, `SmartSpeakerDecorator`, `PartySpeakerDecorator` |
| Behavioural | **Observer** | `Subject`, `OrderNotification`, `Observer`, `EmailNotification`, `TelegramNotification` |

**Singleton (creational).** The order history must be one shared list for the whole program, so that
placing, viewing and undoing orders always work with the same data. A private constructor and
`getInstance()` (lazy, thread-safe) guarantee a single instance.

**Decorator (structural).** Each customisation wraps the speaker (or the previous customisation) and adds
its own price and text. Any number of extras can be combined without a subclass for every combination.
Undo is simple: take off the outer layer with `getDecorated()`.

**Observer (behavioural).** `Order` only informs a `Subject`; it does not know how the user is notified.
Notification channels subscribe and unsubscribe at runtime. A new channel (e.g. SMS) needs one new
class and no changes to the order logic.

## 4. OOP principles

- **Encapsulation:** all fields are `private`; access is through public methods (`Speaker`, `Order`, `CustomPreference`, ...).
- **Inheritance:** `SmartSpeaker`/`PartySpeaker` extend `Speaker`; `SmartSpeakerDecorator`/`PartySpeakerDecorator` extend `SpeakerDecorator`.
- **Abstraction:** `ICustomOrderPreferences`, `PaymentMethod`, `Subject`, `Observer` and the abstract classes `Speaker` and `SpeakerDecorator`. The order logic works only with these types.
- **Polymorphism:** one `ICustomOrderPreferences` variable holds a speaker or any decorator chain; `getCost()`/`getDescription()` behave according to the real object. `PaymentMethod` and `Observer` work the same way.

## 5. Class diagram

`class_diagram_19791_19768_19599.png` (image)

## 6. Git log usernames and student IDs

| Git username | Student ID | Name |
|---|---|---|
| `https://github.com/uzbekreactdev` | `00019791` | Member 1 |
| `https://github.com/asilbeknorbekov` | `00019768` | Member 2 |
| `https://github.com/islom1512khalmuratov-beep` | `00019599` | Member 3 |

Git log screenshots: git log screenshots are also provided in the ./src/resources

## 7. How to run and notes

- Java 16 or newer is required (the code uses `Stream.toList()`).
- Start the program from `Main.main(String[] args)` in IntelliJ IDEA, or from a terminal:

  ```
  javac -d out src/*.java
  java -cp out Main
  ```
- Initial order number is 1001. Data is kept in memory only and is reset when the program stops.
- Speaker IDs: Smart 101-103, Party 201-203. Enter `0` in the speaker or preference list to cancel / go back.
- Payment and notifications are simulations; use any 16-digit test card number.
- Only one order is processed at a time.

## 8. AI LOGS
I have provided the AI logs as separete PDF file. and also provided detailed description on how we used it inside the resources AI_log.txt file.
