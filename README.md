#TailorShopSystem
-------------------
A Java Object-Oriented Programming (OOP) console application for managing a tailoring shop's customers, measurements, orders, pricing breakdowns, payment tracking, 
and CSV persistence.

##Team Members
--------------
- Farah Ali
- Zainab Mohammed
- Tabarak Ibrahim
- Mina Riyad

##Project Structure
-------------------
- 'src/': Java source files (Main, TailorShop, ShopStorage, Customer, Measurements, Order, Garment, Suit, Dishdasha, Abaya, Alterable, InvalidMeasurementException,
-  OrderNotFoundException).
- 'data/': Sample CSV data files loaded and saved by ShopStorage.

##Features
----------
- Add customers and validate measurements (InvalidMeasurementException).
- Create orders with garments and view itemized price breakdowns and fitting/pickup dates.
- List orders due this week and filter unpaid orders.
- Record payments / mark orders collected.
- Load from and save changes back to data/*.csv on exit.

##Running the Project
---------------------
1. Open the inner project folder containing src/ and data/ in IntelliJ IDEA.
2. Configure a valid JDK and mark src as a Sources Root.
3. Run Main.main() and use the interactive menu (1–7; choose 7 to save and exit).
