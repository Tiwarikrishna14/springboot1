# Customer and location fields

Migration: `V30__update_customer_and_location_fields.sql`.
Existing customer values are preserved by renaming columns. New columns use
`ADD COLUMN IF NOT EXISTS`. The migration stops for manual reconciliation if
both an old and new column name exist, rather than discarding either value.

## Business customers

| Request/response field | Database column | Change |
| --- | --- | --- |
| `no` | `no` | Renamed from `customerCode` / `customer_code` |
| `name` | `name` | Existing |
| `address` | `address` | Existing |
| `address2` | `address2` | New, required on create/update, max 500 |
| `city` | `city` | Existing |
| `postalCode` | `postal_code` | Renamed from `pincode` |
| `stateCode` | `state_code` | New, required on create/update, max 20 |
| `phoneNo` | `phone_no` | Renamed from `phone` |
| `opsRep` | `ops_rep` | New, optional, max 120 |
| `salesCode` | `sales_code` | New, optional, max 64 |
| `email` | `email` | Existing |
| `contactPersonPhoneNo` | `contact_person_phone_no` | New, optional, max 40 |

The existing `state` field remains separate from `stateCode`.
Request bodies also accept the legacy `customerCode`, `pincode`, and `phone`
names. Responses use only the new names. Callers reading the old response
names must update. Customer numbers remain immutable through the update endpoint.
The location lookup query parameter `customerCode` is unchanged.

Existing rows may have null `address2` and `state_code`: no values are invented
for historical records. Customer create/update requests require both fields to
be nonblank. The database columns stay nullable to preserve existing records.

## Business customer locations

Only these optional fields are added to locations; existing fields keep their names.

| Request/response field | Database column | Maximum length |
| --- | --- | --- |
| `customerPostingGroup` | `customer_posting_group` | 64 |
| `genBusinessPostingGroup` | `gen_business_posting_group` | 64 |
| `paymentTerm` | `payment_term` | 64 |
| `gsnNo` | `gsn_no` | 64 |
| `customerGroupCode` | `customer_group_code` | 64 |

`gsnNo` follows the supplied spelling “GSN No.”. All new fields are saved and
returned by create/update and included in get/list responses. PUT requests
replace optional field values; omitted optional fields become null.

## Verification

Run `mvn -Dtest=CustomerFieldsTest test` for local request validation,
legacy-input aliases, response names, and create/update service mappings.
These tests use mocked repositories and do not verify PostgreSQL migrations.
The HTTP examples in `customer-location-fields.http` can be run against an
authorized test server with suitable IDs and an access token.
