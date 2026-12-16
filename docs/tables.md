Entities: 
1) merchant - information related to merchant, merchant kyc info, merchant_id, merchant_name
2) order_record - payment gateway is going to create this, include information like item user wanted to purchase, the 
amount notes , all these things
3) payment - handle the real payment, order popup is opened, and now you can make payment , you have various payment 
method
4) app_user -merchants, admins etc.
5) customer - more information of customers like phone_number, name etc.
6) api_key - a merchant needs to create api_key , only via api_key merchant can contact Razorpay backend
7) merchant_webhook_config -  merchant will be onboard their webhook.
8) refund - it's going to have its own lifecycle
9) payment_transition_logs - helps in auditing (Authorized to capture etc.)
10) card_token - relation with vault_card ⇒ contains info like vault_id, merchant_id .
11) vault_card - some digits
12) webhook_event - check when it was fired, what payload was event.
13) settlement - store information 
14) sett


```mermaid
erDiagram
    Merchant {
        UUID Id PK "primary key for merchant"
        String name "name of merchant"
        string email "email of merchant"
        string business_name "name of the business which merchant owns"
        string status "status is active/inactive/kyc pending"
        string gst_id "form data"
        string pan "unique of merchant"
        string settlement_bank_account "bank account of merchant"
        string settlement_ifsc "bank ifsc"
        string settlement_account_holder_name "account holder name of merchant in that bank"
        string settlement_bank_account 
        datetime created_at
        datetime updated_at
        string created_by
        string updated_by
    }
    
    API_KEY {
      UUID id PK
      UUID merchant_id FK
      string key_id UK
      string key_secret_hash
      string webhook_secret_hash
      string environment "test environment or live environment"
      boolean enabled
      datetime last_used_at
      datetime created_at
      datetime roatated_at "merchant can use two api keys. one is rotated and one which is not rotated. "
      datetime grace_period_expires_at "allow us to use api key even if its rotated. because its grace period has not expired. rotated key will be used until the grace period expires."
    }
    
    APP_USERS {
        UUID id PK
        UUID merchant_id FK
        string email UK
        string password_hash
        string role "merchant/admin"
    }
    
    CUSTOMERS {
        UUID id PK ""
        UUID merchant_ik FK "customer can via merchant only as its b2b"
        string name 
        string email_id
        string phone
        string gst_id
        datetime created_at
        datetime updated_at
    }
    
    MERCHANT_WEBHOOK_CONFIG {
        UUID id PK
        UUID merchant_id FK ""
        string target_url ""
        string event_type_filter "which event happens this should be called"
        boolean enabled ""
        string webhook_secret ""
        datetime created_at ""
    }
    
    ORDER {
        UUID id PK
        UUID merchant_id FK
        string idempotency_id "only one order, no duplicate"
        long amount
        string status
        int attempts
        jsonb nodes
        datetime expires_at
        datetime created_at
        datetime updated_at
    }
    
    PAYMENT {
        UUID id PK
        UUID order_id FK
        UUID merchant_id FK
        string idempotency_key
        long amount
        string status "Payment object lifecycle"
        string method
        jsonb method_details
        string bank_reference
        string error_code
        string error_description
        long refunded_amount
        datetime captured_at
        datetime settled_at
        datetime created_at
        datetime updated_at
    }
    REFUND {
        UUID id PK
        UUID payment_id FK
        UUID merchant_id FK
        long amount
        string status
        string bank_reference
        string error_code
        string error_description
        datetime processed_at
        datetime created_at
    }
    
    PAYMENT_TRANSITION_LOG {
        UUID id PK
        UUID payment_id FK
        string from_status ""
        string to_status ""
        string event_type ""
        string actor ""
        string reason ""
        datetime occurred_at ""
    }
    
    VAULT_CARD {
        UUID id PK ""
        bytes encrypted_pan ""
        bytes encrypted_dek "random string generate used to encrypt pan"
        string last_four_digit_pan ""
        string brand ""
        string bin ""
        int expiry_month ""
        int expiry_year ""
    }
                 
    CARD_TOKEN {
        UUID id PK ""
        string token UK ""
        UUID vault_card_id FK ""
        UUID customer_id FK ""
        UUID merchant_id FK ""
        datetime created_at "" 
        datetime updated_at ""
    }  
    
    WEBHOOK_EVENT { 
        UUID id PK ""
        UUID merchant_id FK ""
        string event_type ""
        jsonb payload ""
        string target_url ""
        string status
        int attempts
        int last_response_code
        datetime next_retry_at
        datetime last_retry_at
        datetime created_at
        datetime delivered_at
    }
    
    DLQ_EVENT {
        UUID id PK ""
        UUID webhook_eveent_id ""
        UUID merchant_id " "
        string final_error ""
        datetime moved_at ""
        datetime replayed_at ""
    }
    
    SETTLEMENT {
        UUID id PK ""
        UUID merchant_id ""
        long gross_amount ""
        long refund_amount ""
        long fee_amount ""
        long gst_amount ""
        long net_amount ""
        string status ""
        string bank_reference ""
        datetime settlement_date ""
        datetime processed_at ""
        datetime created_at ""
    }
    
    SETTLEMENT_PAYMENT {
        UUID settlement_id PK,FK
        UUID payemnt_id PK,FK
    }
        
    Merchant||--|{APP_USERS:"has"
    Merchant||--o{API_KEY:"has"
    Merchant||--o{CUSTOMERS:"has"
    Merchant||--|{MERCHANT_WEBHOOK_CONFIG:"configures"
    
    ORDER||--o{PAYMENT::"has"
    PAYMENT||--o{PAYMENT_TRANSITION_LOG:"logged by"
    
    VAULT_CARD ||--o{CARD_TOKEN:"tokenize"
    SETTLEMENT ||--o{ SETTLEMENT_PAYMENT: "includes"
    WEBHOOK_EVENT ||--o| DLQ_EVENT: "dead-lettered"
```

