# API Documentation

Base URL used by the Android app today:

`https://techwithus.in/travels-booking/api/`

Every route is `GET` or `POST` to `index.php` with `?api=<name>`. Apache rewrite base is `/travels-booking/api/`. Example: `https://techwithus.in/travels-booking/api/?api=login`.

The Angular admin portal is at `https://techwithus.in/travels-booking/admin/` and calls the same query names with base `/travels-booking/api/`.

None of these routes, except the login script's own PHP `session_start`, read a session or token. Sending another user's id in the body is enough to attribute or, on most routes, to read and change any row.

## Response shapes

Two envelopes are in production. Clients already branch on both.

Wrapped (list and details):

```json
{ "Response": { "Message": "text", "Success": 1 } }
```

Flat (create booking, update booking, add bus, register, add payment):

```json
{ "Message": "text", "Success": 1 }
```

Status and delete:

```json
{ "success": true, "message": "text" }
```

`Success` may be the number `1` or the string `"1"`. Android login checks the string `"1"`. The Angular `isSuccess` helper accepts either.

## Identifiers

| Name | Meaning |
| --- | --- |
| `bookingtable.id` | Numeric primary key. Used by details, edit, and delete. |
| `bookingtable.booking_id` | Public code, `ST` + `ymdHis` + two digits. Used by status update and by add-payment lookup. |
| `paymentdetailtable.booking_id` | Stores the numeric `bookingtable.id`, not the public code. |

## POST `?api=login`

Form body: `user_name`, `password`.

`user_name` matches `usertable.mobile` or `usertable.email`. The row must have `deletestatus = 'N'`. Password check is `MD5(password)` compared to `usertable.password`.

Success `Response`:

- `Message`: `Login Successful`
- `Success`: `"1"`
- `UserDetails.user_id`, `name`, `mobile`, `user_type` (`common_master.name` for `stafftype_id` where `type_id = 3` and `del_flag = 0`)

Failure messages: `Incorrect Password`, `User Not Found`, `Invalid Request`.

Side effects: inserts `userlog` (including the MD5 password), sets `login_status = 1`, writes PHP session fields. Later APIs do not read that session.

SQL is string-concatenated. This route is not safe against injection.

## POST `?api=register`

JSON: `name`, `mobile`, `gender`, `createdby`. Optional `email`.

Inserts `usertable` with `stafftype_id = 63`, `password = md5(mobile)`, `activestatus = Y`, `deletestatus = N`.

Success: `{ Message, Success: 1, UserID }`.

No duplicate-mobile check.

## POST `?api=getuserlist`

Returns `{ Response: { Success, UserList } }` for rows with `activestatus = Y` and `deletestatus = N`, excluding mobiles `8839810283` and `8719952417`.

`UserList` is `SELECT *`, so each object includes `password` and the misspelled column `cretatedby`.

## POST `?api=deleteuser`

Form: `id` (numeric `userid`), `deleteStatus` `Y` or `N`.

Sets `usertable.deleteStatus`. Response uses `success` / `message`.

## POST `?api=newbooking`

JSON required: `customer_name`, `mobile`, `address`, `from_city`, `to_city`, `from_date`, `bus_type`, `session`, `kilometer`, `total_amount`, `notes`, `booked_by`.

Also read: `advance_amount`, `selected_payment_method`.

Behavior:

1. Select `customertable.id` by `mobile_number`. If missing, insert name, mobile, address.
2. Generate a unique `ST...` booking code.
3. Insert `bookingtable`. `running_type` is always `"3"`. `from_date` is passed through `strtotime`.
4. Insert one `paymentdetailtable` row with `booking_id` = the new numeric id, amount = advance, method = selected method, `payment_date = NOW()`.

Success: `{ Message, Success: 1, CustomerID, BookingID, PaymentID }` where `BookingID` is the public code.

There is no bus-overlap check. `booked_by` is whatever the client sent.

## POST `?api=updatebooking`

JSON required: `bookingNumber` (numeric `bookingtable.id`), plus the same booking fields as create.

Updates the customer matched by mobile, then updates that booking row. Then runs:

`UPDATE paymentdetailtable SET payment_received = ?, payment_method = ?, payment_date = NOW() WHERE booking_id = ?`

That changes every payment row for the booking. It does not insert.

## POST `?api=updateStatus`

Form: `booking_id` (public code), `status` (any string; not validated).

`UPDATE bookingtable SET status = ? WHERE booking_id = ?`.

## POST `?api=deletebooking`

Form: `id` (numeric), `deleteStatus` `Y` or `N`.

Sets `bookingtable.deleteStatus`. Does not delete payments.

## POST `?api=latestbooking`

Form or the Android string body should include `status`.

`Pending` or `Confirmed`: active, not deleted, `from_date >= today`, exact status.

`Other`: active, not deleted, status not in `Pending` or `Confirmed`.

Before the select, every `Confirmed` row with `from_date < today` is updated to `Completed`.

`Response.LatestBookings[]` fields used by the clients: `id`, `BookingID`, `CustomerName`, `Mobile`, `from_address`, `to_address`, `from_date`, `bus_type`, `session_time`, `total_running_distance`, `asking_amount`, `status`, `runningtype`, `BusNumber`, `other_remark` is not selected by this query.

## GET `?api=getdetailsbyid&booking_id={numericId}`

`Response.BookingDetails`: booking columns plus `runningtype`, `username` (joined `usertable.name`), `customername`, `mobile_number`, `address`.

`Response.PaymentDetails`: rows from `paymentdetailtable` where `booking_id` equals the numeric id. Columns: `id`, `booking_id`, `payment_received`, `payment_method`, `payment_date` (`date`, not datetime).

`payment_method` on the server is an enum: `Cash`, `Online`, `Bank`, `Cheque`. The current screens send only Cash and Online. Sending another value makes the insert fail.

## POST `?api=updatepayment`

JSON: `booking_id` (public code), `advance_amount`, `payment_method`.

Looks up the numeric id, then inserts a new payment row. Does not update older rows.

## POST `?api=addbus`

JSON: `bus_name`, `bus_number`, `bus_type`, `bus_capacity`, `added_by`.

Inserts `busdetailstable` (`bustype`, `buscapacity`, `added_by`). Success includes `BusID`.

## POST `?api=getbuslist`

`Response.BusList`: `SELECT *` from `busdetailstable` where `activeStatus = Y` and `deleteStatus = N`.

If a non-empty `status` form field is posted, the script calls `bind_param` on SQL that has no placeholder and will fail.

## POST `?api=deletebus`

Form: `id`, `deleteStatus` `Y` or `N`. Updates `busdetailstable.deleteStatus`.

## GET `?api=latestbookingnew&status={status}&bus_number={number}`

Bookings whose `bus_type` starts with `bus_number`, exact status, not deleted. `Response.Bookings` (not `LatestBookings`).

The included file references `../include/conn.php`, which is the wrong path when routed through `index.php`. It works only because `index.php` already connected.

## GET `?api=sharemonthdata&month_year=YYYY-MM&status={status}`

`from_date LIKE 'YYYY-MM%'`, same status rules as the latest-booking list, including the "today or later" clause for a specific status.

`Response.Bookings` is an object keyed by bus number. Each value is an array of booking rows.

Same fragile include path as `latestbookingnew`.

## GET `?api=getrunningtype`

Selects `runningtypetable` into `Response.InvoiceList`. The script does not include `conn.php` itself. The Android running-type control is commented out. Create and update ignore the client and store `3`.

## Not routed or not working

| Call | State |
| --- | --- |
| `?api=customerlist` | Includes missing `get/get_customer_list.php`. |
| `get/getcustomerlist.php` | Unrelated invoice SQL, includes missing `connection.php`, not in the switch. |
| `post/addcustomer.php` | Includes missing `connection.php`, not in the switch. Customers are created inside `newbooking`. |

## Endpoint map the target Node API must cover

Existing behavior above, plus the gaps the product spec adds. New routes do not exist yet. Proposed paths, all under the same host prefix, all requiring the token's `owner_id`:

| Area | Methods |
| --- | --- |
| Auth | login, logout, me |
| Dashboard | counts and sums for the owner |
| Bookings | list, get, create, update, status, soft-delete |
| Payments | list by booking, create (insert only) |
| Buses | list, create, update, activate, soft-delete |
| Drivers | list, create, update, assign to a booking |
| Customers | list, search, get with bookings and payments, create, update |
| Schedule | month + bus, booked dates |
| Reports | daily, monthly, bus-wise, cash, online, pending, completed |
| Users | list, create, soft-delete, limited to the owner |
| Profile | read and update own name and password |

Until those exist, Android and the admin portal must keep calling the PHP names in this file.
