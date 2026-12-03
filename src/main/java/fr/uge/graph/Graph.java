package fr.uge.graph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Spliterator;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public interface Graph<E> {
	int vertexCount();
	static int MAX = 46_340;
	public E addEdge(int from,int to, E value);
	public Optional<E> getEdge(int from, int to);
	public int edgeCount();
	public IntStream neighbors(int v);
	public int degree(int v);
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
	public E removeEdge(int from, int to);
	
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
		private int edgeCount;
		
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
		
		private int index(int from, int to) {
			Objects.checkIndex(from, vertexCount);
			Objects.checkIndex(to, vertexCount);
			return from * vertexCount + to;
		}
		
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
		
		public Optional<E> getEdge(int from, int to) {
			return Optional.ofNullable(matrix[index(from, to)]);
		}
		
		public int edgeCount() {
			return edgeCount;
		}
		
//		public IntStream neighbors(int v) {
//			Objects.checkIndex(v, vertexCount);
//			return IntStream.range(0, vertexCount).filter(to -> matrix[v * vertexCount + to] != null);
//		}
		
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
		
//		public List<Edge<E>> edges(int v) {
//			return neighbors(v).mapToObj(to -> new Edge<>(v, to, matrix[v * vertexCount + to])).toList();
//		}
		
		public Iterable<Edge<E>> edges(int v) {
			Objects.checkIndex(v, vertexCount);
			return () -> new Iterator<>() {
				private int column = nextColumn(0);
				private int lastColumn = -1;
				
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
			};
		}
		
		public E removeEdge(int from, int to) {
			var index = index(from, to);
			var result = matrix[index];
			if (result != null) {
				matrix[index] = null;
				edgeCount--;
			}
			return result;
		}
		public int degree(int v) {
			Objects.checkIndex(v, vertexCount);
			var count = 0;
			for (var to = 1; to < vertexCount; to++) {                  // bug : commence à 1 au lieu de 0 → JUnit
				if (matrix[v * vertexCount + to] != null) {count++;}    // pas d'espaces dans {count++;} → Checkstyle
			}
			return count;
		}

		public String toString() {                                      // pas de @Override, pas de Javadoc → PMD, Javadoc
			String result = "";
			for (var v = 0; v < vertexCount; v++) {
				result += v + " -> " + neighbors(v).boxed().toList() + "\n";   // += sur un String dans une boucle → PMD/SpotBugs
			}
			return result;
		}
	}
}
