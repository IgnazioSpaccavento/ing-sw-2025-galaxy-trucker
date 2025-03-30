import json

# Definizione delle sostituzioni
mapping = {
    0: "SM",  # Da 0 a "SM" (SMOOTH)
    1: "S",   # Da 1 a "S" (SINGLE)
    2: "D",   # Da 2 a "D" (DOUBLE)
    3: "U"    # Da 3 a "U" (UNIVERSAL)
}

# Percorso del file
file_path = "shield_tiles.json"

# Leggi il file JSON
with open(file_path, 'r') as file:
    data = json.load(file)

# Effettua le sostituzioni per ogni tile
for tile in data:
    # Sostituisci i valori dei connettori
    tile["topConnector"] = mapping[tile["topConnector"]]
    tile["rightConnector"] = mapping[tile["rightConnector"]]
    tile["bottomConnector"] = mapping[tile["bottomConnector"]]
    tile["leftConnector"] = mapping[tile["leftConnector"]]

# Scrivi il file JSON aggiornato
with open(file_path, 'w') as file:
    json.dump(data, file, indent=4)

print(f"File {file_path} aggiornato con successo!")