import pandas as pd
import os

data = {
    'Name': ['John Doe', 'Jane Smith', 'Bob Johnson'],
    'Email': ['john.doe@example.com', 'jane.smith@example.org', 'bob.johnson@example.net'],
    'Company': ['Acme Corp', 'Beta Ltd', 'Charlie Inc']
}

df = pd.DataFrame(data)

os.makedirs('data', exist_ok=True)
df.to_excel('data/contacts.xlsx', index=False)

print("Created data/contacts.xlsx")
