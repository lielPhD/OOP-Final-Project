# Project Structure

```text
src/
├── users/
│   ├── Admin.java
│   ├── Borrower.java
│   ├── Faculty.java
│   └── Student.java
├── services/
│   ├── AuthPage.java
│   ├── LogIn.java
│   ├── SignIn.java
│   └── BorrowingService.java
├── databases/
│   ├── Users.json
│   ├── Admin.json
│   ├── Faculty.json
│   └── Students.json
├── equipments/
│   ├── Equipment.java
│   ├── Laptop.java
│   ├── Projector.java
│   ├── Camera.java
│   ├── Speaker.java
│   ├── Mouse.java
│   ├── Keyboard.java
│   ├── HDMI.java
│   ├── VGA.java
│   ├── ExtensionCord.java
│   ├── PhoneCharger.java
│   └── LaptopCharger.java
└── Main.java
```


# Entities

## User

- Fields: Id, username, email, password, access level  
- Subclass: admin, borrower

1. Admin  
* *One account is hard coded in the user database.*  
* Only admin account can create new admin account  
* Access level: 1  
    
2. Borrower  
* Unique fields : credit score  
  1. Faculty  
* Can borrow without an admin authorization  
* Faculty exclusive equipments  
* Unique fields: Staff id  
* Access level: 2

  2. Student  
* Can only borrow with admin authorization  
* Unique fields: Student number  
* Access level: 3

## Equipment

* Fields: Id, equipment name, available count, total count, brand, status, condition  
* Static int for counts  
* Subclasses: Laptop, projector, camera, speaker, mouse, keyboard, HDMI cable, extension cord, phone charger, laptop charger.

1. Laptop  
   1. Unique fields: Operating system (windows, linux, macOS)  
   2. Access level: 2  
2. Projector  
   1. Unique fields: Connection (hdmi, vga, bluetooth)  
   2. Access level: 2  
3. Camera  
   1. Unique fields: Type (dslr, webcam, mirrorless)  
   2. Access level: 3  
4. Speaker  
   1. Unique fields: Power type (battery, plugin)  
   2. Access level: 3  
5. Mouse  
   1. Unique fields: Connection (bluetooth, wired), type (laser, optical)  
   2. Access level: 3  
6. Keyboard  
   1. Unique fields: Connection (bluetooth, wired), type (membrane, mechanical)  
   2. Access level: 3  
7. Hdmi cable  
   1. Unique fields: Hdmi version (2.0, 2.1, 2.2), length(m)  
   2. Access level: 3  
8. VGA cable  
   1. Unique fields: length  
   2. Access level: 3  
9. Extension cord  
   1. Unique fields: Outlet count, Maximum watts, length(m)  
   2. Access level: 3  
10. Phone charger  
    1. Unique fields: Port type (type c, lightning, micro usb)  
    2. Access level: 3  
11. Laptop charger  
    1. Unique fields: Model  
    2. Access level: 2



# Services 

## Authentication

1. Log In  
   1. Validate email and password (invalid credentials)  
      1. Accepting inputs  
      2. Finding account  
   2. Invoke interface  
2. Sign in  
   1. Validate if email already exist in the database  
      1. Accepting inputs  
      2. Matching to existing accounts  
   2. Add new account to database

## Borrowing

1. Fields: list of users, list of equipments, list of reports  
2. constructor  
   1.   
3. Methods:  
4.  Borrow  
   1. Parameters: borrower id, equipment id, purpose  
   2. Create a new report and pass borrower id, equipment id, and purpose  
   3. Can only borrow available equipments and if available equipment count is at least 1  
   4. Add new transaction report  
5. Return   
1. Parameters: report id  
2. Can only return report with null return date  
3. Switch equipment status from borrowed to available  
4. Add back equipments to the available count  
5. Modify borrower’s credit score depending on return date  
6. Access level: 3  
6. Issue    
   1. Parameters: borrowed date, due date  
   2. Allow admin to modify dates but also have a default value for each  
   3. Supply a new report object with dates  
   4. Access level: 1  
7. Add    
   1. Parameters: equipment name, brand, add date  
8. Remove equipment  
   1. parameters:

## Report

1. fields: borrower id, equipment id, purpose, borrow date, due date, return date  
2. constructor:   
   1. Field: borrower id, equipment id, purpose  
3. Getter methods


# Interface

| Interface | Borrow Interface | Return interface | Issue interface | Add equipment interface | Remove equipment interface |
| :---- | :---- | :---- | :---- | :---- | :---- |
| Admin  | no | no | yes | yes | yes |
| Faculty  | yes | yes | no | no | no |
| Student  | yes | yes | no | no | no |

1. Admin interface  
   1. Dashboard  
      1. Home   
      2. Admin list  
      3. Borrower list  
         1. All borrower list  
         2. Student list  
         3. Faculty list  
      4. Equipment list  
      5. Record list  
      6.   
2. Borrower interface  
   1. Dashboard  
      1. Borrow history  
      2. Current borrowing  
   2. Borrow equipment  
   3. 

1. Borrow interface  
   1. Ask user id  
   2. Ask equipment id  
2. Return interface  
3. Issue interface  
4. Add equipment interface  
5. Remove equipment interface

# Database
JSON database

1. User  
   1. Borrowers  
      1. User id  
      2. Name  
      3. email  
      4. Credit  
      5. Instance (faculty, student)  
   2. Student  
      1. Student id  
      2. Program  
      3. Year level  
   3. Faculty  
      1. Staff id  
      2. Department  
      3. college  
   4. Admin  
      1. Admin id  
      2. name  
2. Equipments  
   1. Equipment id  
   2. Name  
   3. Available  
   4. Total  
   5. Brand  
   6. status  
3. Reports   
   1. Borrowed equipments  
   2. Due equipments  
   3. Overdue equipments

# Rules

Process  
Borrow 

1. start  
2. Student went to the laboratory  
3. They log in on their account  
4. They borrow equipment in their interface  
5. They went to an admin  
6. Admin checks the list  
7. They issue the student with the equipment  
8. End

Return

1. Start  
2. Student went to the laboratory  
3. They log in on their account  
4. They return equipment in their interface  
5. They went to an admin  
6. Admin checks the equipment  
7. They verify student’s return  
8. end

Users

* Id  
  * Format: entity \+ count  
* Name  
* Email  
1. Admin  
2. Borrowers  
   1. Faculty  
   2. Student

Borrow

* Valid: borrower access level \<= equipment access level  
* Invalid borrower access level \> equipment access level

Credit System

* Default: 100  
* Credit score : maximum duration  
1. \>50 : 7 days  
2. \<=50 : 3 days  
* Overdue  
1. Returned on time: \+2 credits  
2. Returned overdue: \-5 credits

Access level:

* Determines what is on the user interface or what they can borrow  
* Level 1: admin  
* level 2: faculty  
* level 3: student

# Change logs

Version 0

- First design

# 

Entity

```java
// --- User Instances ---
admin ← NEW Admin(
    id: 1,
    username: "sysadmin",
    email: "admin@school.edu",
    password: "hashed_pw_123",
    accessLevel: 1
)

faculty ← NEW Faculty(
    id: 2,
    username: "rmendoza",
    email: "r.mendoza@school.edu",
    password: "hashed_pw_456",
    accessLevel: 2,
    creditScore: 95,
    staffId: "STF-2024-018"
)

student ← NEW Student(
    id: 3,
    username: "jdelacruz",
    email: "j.delacruz@school.edu",
    password: "hashed_pw_789",
    accessLevel: 3,
    creditScore: 80,
    studentNumber: "2024-00142-MN-0"
)

// --- Equipment Instances ---
laptop ← NEW Laptop(
    id: 101,
    equipmentName: "Latitude 5440",
    availableCount: 5,
    totalCount: 6,
    brand: "Dell",
    status: "Available",
    condition: "Working",
    accessLevel: 2,
    operatingSystem: "Windows"
)

projector ← NEW Projector(
    id: 102,
    equipmentName: "EB-FH52",
    availableCount: 2,
    totalCount: 2,
    brand: "Epson",
    status: "Available",
    condition: "Working",
    accessLevel: 2,
    connection: "HDMI"
)

camera ← NEW Camera(
    id: 103,
    equipmentName: "Alpha a6400",
    availableCount: 3,
    totalCount: 3,
    brand: "Sony",
    status: "Available",
    condition: "Working",
    accessLevel: 3,
    type: "Mirrorless"
)

speaker ← NEW Speaker(
    id: 104,
    equipmentName: "Charge 5",
    availableCount: 4,
    totalCount: 4,
    brand: "JBL",
    status: "Available",
    condition: "Working",
    accessLevel: 3,
    powerType: "Battery"
)

mouse ← NEW Mouse(
    id: 105,
    equipmentName: "M720 Triathlon",
    availableCount: 10,
    totalCount: 12,
    brand: "Logitech",
    status: "Available",
    condition: "Working",
    accessLevel: 3,
    connection: "Bluetooth",
    type: "Optical"
)

keyboard ← NEW Keyboard(
    id: 106,
    equipmentName: "MK270",
    availableCount: 8,
    totalCount: 10,
    brand: "Logitech",
    status: "Available",
    condition: "Working",
    accessLevel: 3,
    connection: "Wired",
    type: "Membrane"
)

hdmiCable ← NEW HdmiCable(
    id: 107,
    equipmentName: "Ultra High Speed HDMI",
    availableCount: 15,
    totalCount: 15,
    brand: "UGREEN",
    status: "Available",
    condition: "Working",
    accessLevel: 3,
    hdmiVersion: "2.1",
    lengthMeters: 3.0
)

vgaCable ← NEW VgaCable(
    id: 108,
    equipmentName: "HD15 VGA Cable",
    availableCount: 6,
    totalCount: 6,
    brand: "Generic",
    status: "Available",
    condition: "Working",
    accessLevel: 3,
    lengthMeters: 5.0
)

extensionCord ← NEW ExtensionCord(
    id: 109,
    equipmentName: "Heavy Duty Strip",
    availableCount: 7,
    totalCount: 8,
    brand: "Omni",
    status: "Available",
    condition: "Working",
    accessLevel: 3,
    outletCount: 6,
    maxWatts: 2500,
    lengthMeters: 3.0
)

phoneCharger ← NEW PhoneCharger(
    id: 110,
    equipmentName: "25W USB-C Adapter",
    availableCount: 12,
    totalCount: 12,
    brand: "Samsung",
    status: "Available",
    condition: "Working",
    accessLevel: 3,
    portType: "Type C"
)

laptopCharger ← NEW LaptopCharger(
    id: 111,
    equipmentName: "65W USB-C Power Adapter",
    availableCount: 5,
    totalCount: 6,
    brand: "HP",
    status: "Available",
    condition: "Working",
    accessLevel: 2,
    model: "PA-1650-86"
)

// --- Key Rules in Pseudocode ---
FUNCTION createAdmin(actor, newAdminData):
    IF actor IS NOT Admin OR actor.accessLevel ≠ 1:
        RETURN ERROR "Only an Admin can create an Admin account"
    RETURN NEW Admin(newAdminData)

FUNCTION canBorrow(borrower, item, isAdminPresent):
    IF borrower.accessLevel > item.accessLevel:
        RETURN FALSE   // Lower privilege level (higher number) cannot access higher-restricted gear
    IF borrower IS Student AND NOT isAdminPresent:
        RETURN FALSE   // Student requires an admin present
    IF item.availableCount ≤ 0:
        RETURN FALSE
    RETURN TRUE


```

Log in

1. User inputs email and password

	Case 1: Correct email and correct password

1. system checks email in the user database. found  
2. system matches the email's password to the input password. Valid  
3. system invokes an interface according to the account’s type

	Case 2: correct email and incorrect password

1. The system checks email in the user database. Found  
2. The system matches the email's password to the input password. Invalid  
3. 