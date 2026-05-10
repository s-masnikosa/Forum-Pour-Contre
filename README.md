# Forum Pour ou Contre (Java RMI)

# Compilation

```bash
  make
```



# Options :

```bash
  --sname="le nom du serveur"
  --delay="le delay entre les interactions déclenché par l'utilisateur"
  --port="le port du serveur"
  --topic="un topic de pour ou contre"
  --proof="Verification des avis par le Critical Thinker"
```



# Execution du Serveur

```bash
  java Server --port=<INT> --sname=<STRING>
```



# Ajout de User  

```bash
	java User --delay=<INT> --sname=<STRING>

	java Influencer --delay=<INT> --sname=<STRING>

	java CritThink --delay=<INT> --sname=<STRING> --proof=<INT>
```



# Ajout de topic

```bash
		java Proposer --topic=<String> --sname=<STRING>
```



# Ajout de  Consensus Finder

```bash
		java ConsFind --delay=<INT> --sname=<STRING>
```
