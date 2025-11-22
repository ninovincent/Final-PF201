# Parking Toll System - Complete Guide

## System Overview

This Parking Toll System is a comprehensive solution for managing parking lots, collecting tolls, and processing payments. The system supports three types of users with different roles and permissions.

## User Types & Roles

### 1. Admin
- **Responsibilities:**
  - Manage the entire system
  - Add new parking lots
  - Approve user registrations
  - View all parking lots and slots
  - Generate revenue reports
  - Monitor all parking sessions

- **Key Features:**
  - Full system access
  - User management
  - Revenue analytics
  - System-wide monitoring

### 2. Parking Operator
- **Responsibilities:**
  - Manage assigned parking lots
  - Process payments from drivers
  - Monitor slot availability
  - Generate revenue reports for their lots

- **Key Features:**
  - Add parking lots (assigned to them)
  - Process toll payments
  - View slot status
  - Revenue tracking

### 3. Driver
- **Responsibilities:**
  - Enter and exit parking
  - Pay for parking time
  - View parking history

- **Key Features:**
  - Find available parking slots
  - Start parking sessions
  - End sessions and pay tolls
  - View payment history

## How the System Works

### 1. Parking Lot Management
- **Creating Parking Lots:**
  - Admin/Operators can add new parking lots
  - Set hourly, daily, and premium rates
  - Define total number of slots
  - System automatically creates individual parking slots

- **Slot Types:**
  - **Regular Slots (80%):** Standard parking at base rate
  - **Premium Slots (15%):** Higher rate for better locations
  - **Handicap Slots (5%):** Accessible parking

### 2. Parking Session Flow

#### Driver Entry Process:
1. Driver selects a parking lot
2. System shows available slots
3. Driver chooses a slot
4. System creates parking session
5. Slot status changes to "Occupied"
6. Entry transaction is recorded

#### Driver Exit Process:
1. Driver selects their active session
2. System calculates duration and amount
3. Slot status changes to "Available"
4. Exit transaction is recorded
5. Payment is processed

### 3. Toll Calculation
- **Time-based pricing:**
  - Rounded up to next hour
  - Different rates for different slot types
  - Premium slots have higher rates

- **Payment Methods:**
  - Cash
  - Card
  - Digital payment

### 4. Revenue Management
- **Real-time tracking:**
  - Daily revenue reports
  - Monthly summaries
  - Per-lot performance
  - Session analytics

## Database Structure

### Core Tables:
1. **tbl_user** - User accounts (Admin, Operator, Driver)
2. **tbl_parking_lot** - Parking lot information
3. **tbl_parking_slot** - Individual parking slots
4. **tbl_parking_session** - Active parking sessions
5. **tbl_toll_transaction** - Payment transactions
6. **tbl_revenue_report** - Revenue analytics

### Key Relationships:
- Parking lots have multiple slots
- Sessions link drivers to slots
- Transactions track payments
- Revenue reports aggregate data

## System Features

### For Admins:
- Complete system oversight
- User approval workflow
- Revenue analytics
- System configuration

### For Parking Operators:
- Lot management
- Payment processing
- Slot monitoring
- Revenue tracking

### For Drivers:
- Easy parking entry/exit
- Transparent pricing
- Payment history
- Account management

## Getting Started

### 1. Default Admin Account:
- **Email:** admin@parking.com
- **Password:** admin123

### 2. Registration Process:
1. New users register with their details
2. Admin approves accounts
3. Users can then login and use the system

### 3. First Steps:
1. Login as admin
2. Create parking lots
3. Approve user registrations
4. Start processing parking sessions

## Business Logic

### Slot Availability:
- Real-time slot status tracking
- Automatic status updates
- Maintenance mode support

### Payment Processing:
- Time-based calculation
- Multiple payment methods
- Transaction logging
- Revenue tracking

### Security:
- User authentication
- Role-based access
- Transaction logging
- Data integrity

## Technical Implementation

### Database:
- SQLite for data storage
- Foreign key relationships
- Indexed queries for performance
- Transaction logging

### Features:
- Real-time calculations
- Automatic status updates
- Comprehensive reporting
- User-friendly interface

## Usage Examples

### Creating a Parking Lot:
1. Admin/Operator logs in
2. Selects "Add Parking Lot"
3. Enters lot details and rates
4. System creates slots automatically

### Driver Parking:
1. Driver enters parking lot
2. Selects available slot
3. Session starts automatically
4. Upon exit, payment is calculated
5. Payment is processed

### Revenue Tracking:
1. View daily/monthly reports
2. Track per-lot performance
3. Monitor payment status
4. Generate analytics

This system provides a complete solution for parking management with toll collection, payment processing, and comprehensive reporting capabilities.
