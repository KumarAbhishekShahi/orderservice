# Domain glossary

- **Order**: a customer's purchase request. Identified by `id`, belongs to a `customerEmail`.
- **Total**: order amount in the single base currency, `NUMERIC(12,2)`, always greater than zero.
- **Status lifecycle**: `PENDING -> PAID -> SHIPPED`; `PENDING -> CANCELLED`. Only `PENDING` orders can be paid or cancelled. No other transitions exist today.
- **Customer email**: the only customer identifier we hold. It is PII.
- **Discount code** (planned, STORY-101): a marketing-managed code that reduces an order total. Marketing must be able to add or expire codes without a code deploy.
