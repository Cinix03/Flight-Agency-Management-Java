namespace java ro.mpp2025.Models

struct Entity {
  1: i64 id
}

struct Agentie {
  1: Entity entity
  2: string nume
}

struct Angajat {
  1: Entity entity
  2: Agentie agentie
  3: string nume
  4: string prenume
  5: string username
  6: string password
}

struct Tuple {
  1: i64 first
  2: i64 second
}

struct Zbor {
  1: Entity entity
  2: string destinatia
  3: string dataSiOraPlecarii
  4: string aeroport
  5: i32 numarLocuriDisponibile
  6: double pret
}

struct Tichet {
  1: Tuple id
  2: Angajat angajat
  3: Zbor zbor
  4: i32 numar
}
