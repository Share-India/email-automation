import pandas as pd
try:
    # Attempt to read XLS file
    df = pd.read_excel('Copy of Marine Open  STOP Active Policy.xls')
    print("Headers:", list(df.columns))
    print("First row:", df.iloc[0].to_dict())
except Exception as e:
    print("Error:", e)
