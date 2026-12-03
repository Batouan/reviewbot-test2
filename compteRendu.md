# Exercice 2 - Enter the matrix

Un graphe orienté est un ensemble de sommets reliés par des arcs. Ici, les sommets sont les entiers de 0 à vertexCount - 1, et il y a au plus un arc de from vers to pour chaque couple de sommets. Chaque arc porte une valeur dont le type est le paramètre de type E du graphe. Les valeurs ne peuvent pas être null.
Une matrice d'adjacence est une table de taille vertexCount x vertexCount où la case (from, to) contient la valeur de l'arc de from vers to, ou null s'il n'y a pas d'arc.
Dans ce TP, la matrice est stockée dans un tableau à une dimension matrix de taille vertexCount * vertexCount, les lignes étant stockées les unes après les autres : la case (from, to) est à l'index from * vertexCount + to. Par exemple, avec 3 sommets, l'arc de 1 vers 2 est stocké dans matrix[1 * 3 + 2], soit matrix[5].
Dans ce TP, l'interface s'appelle Graph et son unique implantation, MatrixGraph, est une classe interne de l'interface. Les utilisateurs ne doivent pas dépendre de MatrixGraph, ils créent un graphe avec la factory method Graph.of.

1. Dans un premier temps, créer une interface Graph qui ne sait que créer un graphe (avec la méthode of) et donner son nombre de sommets (avec la méthode vertexCount).
Voici un exemple d'utilisation
  Graph<String> graph = Graph.of(4);  // 4 sommets, numérotés de 0 à 3
  IO.println(graph.vertexCount());    // 4
                

Si notre implantation utilisait un tableau à deux dimensions, vertexCount() pourrait renvoyer matrix.length. Pourquoi ce n'est plus possible ici ? Que faut-il ajouter à MatrixGraph ?
Écrire l'interface Graph avec les méthodes vertexCount() et of(vertexCount) sachant que of renvoie une instance de MatrixGraph, une classe interne à Graph.
Vérifier que les tests marqués "Q1" passent.

Ce n'est plus possible car la matrice est stockée dans un tableau à une dimension, donc matrice.length renvoie vertexCount * vertexCount. Il faut donc stocker le nombre de sommets dans un champ de MatrixGraph.

```java
public interface Graph<E> {
	int vertexCount();
	public E addEdge(int from,int to, E value);
	public Optional<E> getEdge(int from, int to);
	static int MAX = 46_340;
	
	static <E> Graph<E> of(int vertexCount) {
		if (vertexCount < 0) {
			throw new IllegalArgumentException("vertexCount must be >= 0");
		}
		if (vertexCount > MAX) {
	    throw new IllegalArgumentException("vertexCount is too big");
	  }
		return new MatrixGraph<>(vertexCount);
	}
	
	public static final class MatrixGraph<E> implements Graph<E> {
		private final E[] matrix;
		private final int vertexCount;
		
		private MatrixGraph(int vertexCount) {
			this.vertexCount = vertexCount;
			@SuppressWarnings("unchecked")
			var matrix = (E[]) new Object[vertexCount * vertexCount];
			this.matrix =  matrix;
			super();
		}
		
		public int vertexCount() {
			return vertexCount;
		}
	}
}
```

2. On souhaite maintenant pouvoir ajouter un arc avec addEdge(from, to, value) et lire la valeur d'un arc avec getEdge(from, to).
Avec notre exemple :
  Graph<String> graph = Graph.of(4);
  IO.println(graph.getEdge(0, 1));       // Optional.empty
  IO.println(graph.addEdge(0, 1, "a"));  // null
  IO.println(graph.getEdge(0, 1));       // Optional[a]
  
  IO.println(graph.addEdge(0, 1, "b"));  // a
  IO.println(graph.getEdge(0, 1));       // Optional[b]
                

getEdge renvoie un Optional qui est vide s'il n'y a pas d'arc.
addEdge stocke la valeur et renvoie l'ancienne valeur de l'arc, ou null s'il n'y en avait pas (comme Map.put). Si l'arc existe déjà, sa valeur est remplacée.

Comme on veut un code propre, n'hésitez pas à écrire des petites méthodes privées pour rendre le code plus lisible.
Écrire les méthodes addEdge(from, to, value) et getEdge(from, to).
Vérifier que les tests marqués "Q2" passent.
Note: il existe plusieurs factory methods dans Optional, à vous d'utiliser la bonne.

```java
private int index(int from, int to) {
			Objects.checkIndex(from, vertexCount);
			Objects.checkIndex(to, vertexCount);
			return from * vertexCount + to;
		}
		
		public E addEdge(int from,int to, E value) {
			Objects.requireNonNull(value);
			var index = index(from, to);
			var oldValue = matrix[index];
			matrix[index] = value;
			return oldValue;
			
		}
		
		public Optional<E> getEdge(int from, int to) {
			return Optional.ofNullable(matrix[index(from, to)]);
		}	
```

3. On souhaite ajouter la méthode edgeCount() qui renvoie le nombre d'arcs du graphe.
  Graph<String> graph = Graph.of(4);
  IO.println(graph.edgeCount());  // 0
  graph.addEdge(0, 1, "a");
  graph.addEdge(0, 3, "b");
  IO.println(graph.edgeCount());  // 2
  graph.addEdge(0, 1, "c");
  IO.println(graph.edgeCount());  // 2
                

Ajouter la méthode edgeCount() sachant que l'on veut une implantation ayant une complexité pire cas en O(1).
Vérifier que les tests marqués "Q3" passent.

J'ai ajouté un champ edgeCount à MatrixGraph qui est incrémenté à chaque ajout d'un arc. La méthode edgeCount() renvoie simplement la valeur de ce champ.

```java
private int edgeCount;

public E addEdge(int from,int to, E value) {
  Objects.requireNonNull(value);
  var index = index(from, to);
  var oldValue = matrix[index];
  if (oldValue == null) {
    edgeCount++;
  }
  matrix[index] = value;
  return oldValue;
}

public int edgeCount() {
  return edgeCount;
}
```

4. On souhaite ajouter à l'interface Graph la méthode neighbors(v) qui renvoie les voisins (les sommets to des arcs sortants) de v sous la forme d'un IntStream.
  Graph<String> graph = Graph.of(4);
  graph.addEdge(0, 3, "b");
  graph.addEdge(0, 1, "a");
  IO.println(graph.neighbors(0).boxed().toList());  // [1, 3]
                

En termes d'implantation, l'idée est de créer un IntStream avec range() et de filtrer pour obtenir les indices des voisins.
Implanter la méthode neighbors(int v).
Vérifier que les tests marqués "Q4" passent.


```java
public IntStream neighbors(int v) {
  Objects.checkIndex(v, vertexCount);
  return IntStream.range(0, vertexCount).filter(to -> matrix[v * vertexCount + to] != null);
}
```

5. On souhaite maintenant, réécrire le spliterator sous-jacent d'un IntStream à la main. Cela permet de s'entraîner à écrire un spliterateur et aussi de fournir une implantation un peu meilleure.
Sachant que l'on veut créer un IntStream (pas un Stream), comment s'appelle l'interface du spliterator que l'on doit implanter ?
Quelle méthode de la classe StreamSupport doit-on utiliser pour créer un IntStream à partir de ce spliterator ? Quels doivent être les arguments ?
Pour faire simple, on ne vous demande pas que le spliterator puisse se couper en deux (trySplit). Pour le calcul de la taille approchée (estimateSize()), on peut renvoyer le nombre de voisins qu'il reste si v est connecté à tous les sommets.
Commenter le code de l'ancienne méthode neighbors(int v) et implanter le spliterator sous forme de classe anonyme dans neighbors(int v), avec les méthodes tryAdvance(consumer), trySplit(), estimateSize() et characteristics().
Pourquoi, pour ce cas précis, doit-on aussi fournir une implantation de la méthode getComparator() ?
Vérifier que les tests marqués "Q5" passent.

L'interface du spliterator est Spliterator.OfInt

La méthode de la classe StreamSupport qu'on doit utiliser est StreamSupport.intStream(spliterator, parallel), les arguments vont être le spliterator et false pour indiquer que le stream n'est pas parallèle.

On doit fournir une implantation de la méthode getComparator() car le spliterator est trié (les voisins sont renvoyés dans l'ordre croissant) donc il faut la redéfinir pour qu'elle renvoie null, sinon l'implémentation par défaut de getComparator() lèverait une exception.

```java
public IntStream neighbors(int v) {
  Objects.checkIndex(v, vertexCount);
  var tmp = new Spliterator.OfInt() {
    private int to;
    
    @Override
    public long estimateSize() {
      return vertexCount - to;
    }
    
    @Override
    public int characteristics() {
      return ORDERED | SORTED | DISTINCT | NONNULL;
    }
    
    @Override
    public OfInt trySplit() {
      return null;
    }
    
    @Override
    public boolean tryAdvance(IntConsumer action) {
      while (to < vertexCount) {
        var tmp = to;
        to++;
        if (matrix[v * vertexCount + tmp] != null) {
          action.accept(tmp);
          return true;
        }
      }
      return false;
    }
    
    @Override
    public Comparator<? super Integer> getComparator() {
      return null;
    }
  };
  return StreamSupport.intStream(tmp, false);
}
```

6.  On souhaite maintenant pouvoir parcourir les arcs sortants d'un sommet avec la méthode edges(v). Un arc est représenté par un record interne de Graph
  record Edge<E>(int from, int to, E value) { }
            
et la méthode edges est déclarée dans l'interface avec le type de retour Iterable<Edge<E>>.
  Graph<String> graph = Graph.of(4);
  graph.addEdge(0, 3, "b");
  graph.addEdge(0, 1, "a");
  for (Graph.Edge<String> edge : graph.edges(0)) {
    IO.println(edge);  // Edge[from=0, to=1, value=a] puis
                       // Edge[from=0, to=3, value=b]
  }
            

Dans MatrixGraph, on va implanter une version simple qui renvoie une List. Dans l'interface, le type de retour est Iterable, mais on veut que la classe MatrixGraph déclare que la méthode edges() renvoie une List<Edge<E>>.
Est-ce possible ?
Écrire l'implantation de la méthode edges(int v) en utilisant un stream.
Vérifier que les tests marqués "Q6" passent.


Oui c'est possible car List est un sous-type d'Iterable, donc on peut déclarer que la méthode renvoie une List<Edge<E>> dans MatrixGraph tout en respectant la signature de l'interface.

```java
record Edge<E>(int from, int to, E value) { 
		public Edge {
	    Objects.requireNonNull(value);
	    if (from < 0) {
	      throw new IllegalArgumentException("from < 0");
	    }
	    if (to < 0) {
	      throw new IllegalArgumentException("to < 0");
	    }
	  }
	}
	Iterable<Edge<E>> edges(int v);

...


public List<Edge<E>> edges(int v) {
  return neighbors(v).mapToObj(to -> new Edge<>(v, to, matrix[v * vertexCount + to])).toList();
}

7. Construire une liste à chaque appel de edges(int v) est coûteux alors que l'on pourrait créer les arcs au fur et à mesure. On souhaite remplacer la liste par un Iterable qui lit la matrice à la demande.
L'idée est que edges renvoie un Iterable dont la méthode iterator() renvoie un itérateur qui parcourt la ligne de v au fur et à mesure :
hasNext() indique s'il y a une prochaine case non null.
next() renvoie le prochain Edge

Pour implanter cet itérateur (un itérateur filtrant), on va créer dans le code de l'itérateur une helper method nextColumn(int column) qui prend en paramètre une colonne de la matrice et renvoie la prochaine colonne qui contient une valeur.
Implanter la méthode edges(int v).
Vérifier que les tests marqués "Q7" passent.
Note : Iterable est une interface fonctionnelle, on peut donc utiliser une lambda.

```java
public Iterable<Edge<E>> edges(int v) {
  Objects.checkIndex(v, vertexCount);
  return () -> new Iterator<>() {
    private int column = nextColumn(0);
    
    private int nextColumn(int column) {
      for (var to = column; to < vertexCount; to++) {
        if (matrix[v * vertexCount + to] != null) {
          return to;
        }
      }
      return vertexCount;
    }

    @Override
    public boolean hasNext() {
      return column < vertexCount;
    }

    @Override
    public Edge<E> next() {
      if (!hasNext()) {
        throw new NoSuchElementException();
      }
      var to = column;
      column = nextColumn(column + 1);
      return new Edge<>(v, to, matrix[v * vertexCount + to]);
    }
  };
}
```

8. On souhaite enfin pouvoir supprimer un arc avec removeEdge(from, to) qui supprime l'arc et renvoie sa valeur, ou null s'il n'y avait pas d'arc.
  Graph<String> graph = Graph.of(4);
  graph.addEdge(0, 1, "a");
  IO.println(graph.removeEdge(0, 1));  // a
  IO.println(graph.removeEdge(0, 1));  // null
  IO.println(graph.edgeCount());  // 0
                

Implanter la méthode removeEdge.
Vérifier que les tests marqués "Q8" passent.

```java
public E removeEdge(int from, int to) {
  var index = index(from, to);
  var result = matrix[index];
  if (result != null) {
    matrix[index] = null;
    edgeCount--;
  }
  return result;
}
```

9. Maintenant que l'on a écrit removeEdge, par cohérence, il faut aussi pouvoir supprimer un arc à partir de l'itérateur. La méthode remove() de l'itérateur supprime du graphe l'arc renvoyé par le dernier appel à next().
Implanter la méthode remove de l'itérateur.
Vérifier que les tests marqués "Q9" passent


On ajoute un champ lastColumn à l'itérateur pour stocker la colonne du dernier arc renvoyé par next().

```java

private int lastColumn = -1;

@Override
public Edge<E> next() {
  if (!hasNext()) {
    throw new NoSuchElementException();
  }
  var to = column;
  lastColumn = to;
  column = nextColumn(column + 1);
  return new Edge<>(v, to, matrix[v * vertexCount + to]);
}

public void remove() {
  if (lastColumn == -1) {
    throw new IllegalStateException();
  }
  removeEdge(v, lastColumn);
  lastColumn = -1;
}
```

