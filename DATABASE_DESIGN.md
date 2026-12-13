# Database Design

Source: phpMyAdmin dump `u606446288_statabdi.sql` (6 Dec 2026, MariaDB 11.8). This is the older Satabdi application database. The table layout below is taken from that dump, not inferred from PHP.

## Decision

Do not change this schema now. No new tables, no new columns, no index changes, and no data migration. Android, the admin portal, and the API must read and write the tables that already exist.

The dump’s database name is `u606446288_statabdi`. The database name given for the application is `u606446288_travelsbooking`, with the same account name. Whichever of those two databases the server uses, the code must keep this structure. Credentials stay in `Api/include/conn.php` on the server. That file is gitignored. The password is not stored in this repository.

## Tables the travel app uses

### `bookingtable`

Bookings. About 730 rows in the dump (`id` 43–774). Next id is 775.

| Column | Type | Notes |
| --- | --- | --- |
| `id` | int PK, auto-increment | Details, edit, and delete use this. |
| `booking_id` | varchar(255) | Public code, for example `ST25040714475870`. |
| `customer_id` | int, nullable | FK to `customertable.id`, `ON DELETE CASCADE`. |
| `from_address` | text | Source. |
| `to_address` | text | Destination. |
| `from_date` | date | Real `DATE`, not a string. |
| `bus_type` | text, required | Display text, not a bus id. Live values look like `3297 (55-Seater Non-AC)`. |
| `session_time` | text, required | Free text such as `12 baje`. |
| `total_running_distance` | float | Kilometers. |
| `running_type` | int, required | Always `3` in current writes. |
| `asking_amount` | decimal(10,2) | Total fare. |
| `status` | enum | `Pending`, `Confirmed`, `Cancelled`, `Completed`, `Rejected`. Default `Pending`. |
| `active_status` | enum `Y`/`N` | Default `Y`. Lists require `Y`. |
| `deletestatus` | enum `Y`/`N` | Default `N`. Lists require `N`. |
| `other_remark` | text | Notes. |
| `booked_by` | int, required | `usertable.userid`. |

Index: primary key `id`, key on `customer_id`. No unique key on `booking_id`.

### `paymentdetailtable`

One row per payment. About 1,070 rows. Next id is 1118.

| Column | Type | Notes |
| --- | --- | --- |
| `id` | int PK, auto-increment | |
| `booking_id` | int, nullable | FK to `bookingtable.id` (the numeric id), `ON DELETE CASCADE`. |
| `payment_received` | decimal(10,2) | Amount. `0.00` is stored. |
| `payment_method` | enum | `Cash`, `Online`, `Bank`, `Cheque`. The apps send only Cash and Online. |
| `payment_date` | date | Date only, not a datetime. |

Index: primary key `id`, key on `booking_id`.

Balance is not stored. It is `asking_amount` minus the sum of `payment_received` for that booking.

### `customertable`

| Column | Type |
| --- | --- |
| `id` | int PK, auto-increment. Next id 598. |
| `name` | varchar(255) |
| `mobile_number` | varchar(20) |
| `address` | text |

No unique key on mobile. The booking API still looks up by `mobile_number` and reuses the first match.

### `busdetailstable`

| Column | Type | Notes |
| --- | --- | --- |
| `id` | int PK. Next id 34. | |
| `bus_name` | varchar(255) | Fleet name, for example `SHATABDI` or `SAHU JI`. |
| `bus_number` | varchar(50) | Short number such as `0169`, `3297`, `5400`. Same number can appear twice, once per `bustype`. |
| `bus_image` | varchar(255) | Unused. All dumped rows are null. |
| `bustype` | enum | `Sleeper AC`, `Seater AC`, `Sleeper Non-AC`, `Seater Non-AC`. |
| `buscapacity` | int | Default 0. |
| `added_by` | int | `usertable.userid`. |
| `activeStatus` | enum `Y`/`N` | Default `Y`. |
| `deleteStatus` | enum `Y`/`N` | Default `N`. |

There is no foreign key from `bookingtable.bus_type` to this table. List queries take the first word of `bus_type` and compare it to `bus_number`. A stored value `3297 (55-Seater Non-AC)` matches bus number `3297`.

Active buses in the dump (`deleteStatus = N`) include 0169 (55 seater, AC and Non-AC), 0201, 0102, 5400, 8100, 9700, 7400, 9400, and 5800. 0637, one 3297 row, and 0168 are marked deleted.

### `usertable`

| Column | Type | Notes |
| --- | --- | --- |
| `userid` | int PK. Next id 21. | |
| `name` | varchar(100) | |
| `mobile` | bigint(10) | Login name. |
| `email` | text | Alternate login name. |
| `gender` | char(1) | `M` or `F` in the dump. |
| `stafftype_id` | int | See `common_master`. |
| `password` | text | MD5 hex. |
| `activestatus` | char(1) | |
| `deletestatus` | char(1) | Login requires `N`. |
| `login_status` | int(1) | |
| `cretatedby` | int | Column name is spelled this way. |
| `createdtime` | datetime | Default `current_timestamp()`. |

Every user row in the dump has `stafftype_id = 63` (Admin). Register in PHP also writes `63`.

### `common_master`

Staff labels and other lookups. Column names in the dump are mixed case: `Type_ID`, `Name`. MariaDB treats those as the same columns the PHP reads as `type_id` and `name`.

Staff rows (`Type_ID = 3`, `del_flag = 0`):

| id | Name |
| --- | --- |
| 62 | Super-Admin |
| 63 | Admin |
| 64 | Reception |

The dump does not declare a primary key or foreign key on this table. Do not add one unless a later change is explicitly requested.

### `runningtypetable`

| id | type |
| --- | --- |
| 1 | Up Only |
| 2 | Down Only |
| 3 | Up and Down Both |

Create and update booking always store `3`.

### `userlog`

Login audit. Columns: `id`, `userid` (the typed mobile or email), `password`, `remark`, `userip` (`binary(16)`), `login` (timestamp, default now), `logout` (varchar, required in the dump), `status`.

`logout` is `NOT NULL` and has no default in the dump. `login.php` inserts without `logout`. That insert depends on the server’s SQL mode. Do not alter the column to “fix” it unless login on the server is actually failing.

## Tables in the same database that this app does not use

These belong to an older product catalog. Leave them in place. Do not query them from the travel API.

- `category`
- `product_details`
- `product_type`
- `unit`

## What stays out of scope

The earlier draft that added `owners`, `owner_id`, `drivers`, and `driver_assignments` is withdrawn. Those tables are not in the running database. Owner separation, drivers, and payment reference numbers need new columns, so they wait until a schema change is explicitly approved.

Features that already fit these tables, with no `ALTER`:

- Login, staff list, staff register, staff soft-delete
- Booking create, edit, status, soft-delete, list, monthly list
- Customer reuse by mobile number
- Payment insert and payment history
- Bus add, list, and soft-delete
- Balance calculated in the client from `asking_amount` and `payment_received`
