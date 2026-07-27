# DEnchant

**Enchantements RPG custom**, au-delà du vanilla, appliqués via des
parchemins consommables plutôt qu'une enclume. Catalogue entièrement
défini dans `config.yml` (comme DClass/DRank) : aucun stockage propre au
plugin, les niveaux appliqués vivent directement dans le
`PersistentDataContainer` des objets eux-mêmes.

## Enchantements fournis par défaut

- **Vampirisme** (arme) : soigne l'attaquant d'un pourcentage des dégâts
  infligés.
- **Combustion** (arme) : enflamme la cible touchée.
- **Gel** (arme) : ralentit la cible touchée.
- **Fortune RPG** (outil) : chance supplémentaire de drop bonus à
  chaque bloc cassé, indépendante de l'enchantement Fortune vanilla.

D'autres enchantements peuvent être ajoutés entièrement via `config.yml`,
sans toucher au code, pour peu que leur logique corresponde à un des
types déjà câblés (les nouveaux *types* d'effet demandent du code, voir
Roadmap).

## Fonctionnalités

- **`/enchant apply <enchantement>`** : consomme un parchemin correspondant
  depuis ton inventaire et l'applique à l'objet tenu en main (catégorie
  vérifiée : arme/outil/armure selon l'enchantement).
- **`/enchant give <joueur> <enchantement> [niveau]`** (admin) : donne un
  parchemin. **Astuce** : un parchemin est un objet comme un autre — un
  admin peut aussi l'ajouter directement au catalogue de
  [DShop](../DShop) pour le vendre en jeu, sans aucun code de liaison.
- **`/enchant list`** : enchantements disponibles, niveau max, catégorie.
- Les niveaux appliqués sont visibles en lore sur l'objet et
  correctement mis à jour en cas de montée de niveau (pas de doublon de
  ligne).

## Intégration DAPI

DEnchant **ne consomme ni ne fournit aucun service DAPI**
(`softdepend: [DAPI]` juste pour apparaître dans `/dapi list`) — les
parchemins peuvent être vendus via DShop sans code de liaison (DShop
sait déjà vendre n'importe quel objet).

## Commandes

| Commande | Description |
|---|---|
| `/enchant apply <enchantement>` | Applique un parchemin à l'objet en main. |
| `/enchant list` | Liste les enchantements disponibles. |
| `/enchant give <joueur> <enchantement> [niveau]` | Donne un parchemin (admin). |

## Permissions

| Permission | Défaut | Description |
|---|---|---|
| `denchant.use` | `true` | Appliquer un parchemin. |
| `denchant.admin` | `op` | Donner des parchemins. |

## Configuration (`config.yml`)

```yaml
enchants:
  vampirisme:
    display-name: "&4Vampirisme"
    max-level: 3
    applies-to: WEAPON
    params:
      heal-percent-per-level: 10
```

## Compiler le projet

Dépend de l'API Spigot 26.1.2 et, en `provided`, de DAPI :

```
cd ../DAPI && mvn install
cd ../DEnchant && mvn clean package
```

Voir [`libs/README.md`](libs/README.md) pour la mise en place de l'API Spigot.

## Roadmap / idées d'extension

- Nouveaux types d'effet (ex: dégâts bonus contre un type de mob).
- Craft de parchemins en jeu (table d'enchantement custom) plutôt que
  seulement via `/enchant give`/DShop.

## Licence

MIT — voir [`LICENSE`](LICENSE).
