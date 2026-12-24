# TP 12 — Gestion des fichiers en Java

Ouvrir le dossier dans IntelliJ IDEA avec un JDK 17 ou ultérieur. Marquer `src` comme **Sources Root**, puis lancer `com.example.filemanagement.Main` avec le dossier du projet comme répertoire de travail.

## Fichiers texte et rapport

![Lecture des employés, texte généré et rapport formaté dans IntelliJ](captures/01-lecture-et-ecriture.jpg)

Le programme lit les trois employés fournis dans `data/employees.txt`, relit le texte écrit et affiche le rapport produit par `PrintWriter`.

## Opérations NIO et fichiers binaires

![Copie, déplacement, suppression, flux binaires et métadonnées dans IntelliJ](captures/02-nio-et-binaire.jpg)

Les sorties sont isolées dans un dossier `data/session-*` à chaque exécution. La console montre la suppression d’un fichier puis le cas où il est absent. La copie binaire de l’image contient les mêmes 372 octets que l’original.
