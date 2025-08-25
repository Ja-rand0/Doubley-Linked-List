package edu.iastate.cs2280.hw3;

import java.util.AbstractSequentialList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.NoSuchElementException;

/**
 * @author Christian Salazar
 * Implementation of the list interface based on linked nodes
 * that store multiple items per node.  Rules for adding and removing
 * elements ensure that each node (except possibly the last one)
 * is at least half full.
 */
public class StoutList<E extends Comparable<? super E>> extends AbstractSequentialList<E>
{
  /**
   * Default number of elements that may be stored in each node.
   */
  private static final int DEFAULT_NODESIZE = 4;
  
  /**
   * Number of elements that can be stored in each node.
   */
  private final int nodeSize;
  
  /**
   * Dummy node for head.  It should be private but set to public here only  
   * for grading purpose.  In practice, you should always make the head of a 
   * linked list a private instance variable.  
   */
  public Node head;
  
  /**
   * Dummy node for tail.
   */
  private Node tail;
  
  /**
   * Number of elements in the list.
   */
  private int size;
  
  /**
   * Constructs an empty list with the default node size.
   */
  public StoutList()
  {
    this(DEFAULT_NODESIZE);
  }

  /**
   * Constructs an empty list with the given node size.
   * @param nodeSize number of elements that may be stored in each node, must be 
   *   an even number
   */
  public StoutList(int nodeSize)
  {
    if (nodeSize <= 0 || nodeSize % 2 != 0) throw new IllegalArgumentException();
    
    // dummy nodes
    head = new Node();
    tail = new Node();
    head.next = tail;
    tail.previous = head;
    this.nodeSize = nodeSize;
  }
  
  /**
   * Constructor for grading only.  Fully implemented. 
   * @param head
   * @param tail
   * @param nodeSize
   * @param size
   */
  public StoutList(Node head, Node tail, int nodeSize, int size)
  {
	  this.head = head; 
	  this.tail = tail; 
	  this.nodeSize = nodeSize; 
	  this.size = size; 
  }

  @Override
  public int size() 
  {
    return size;
  }
  
  @Override
  public boolean add(E item)
  {
	    if (item == null) {
	        throw new NullPointerException("Cannot add null item");
	    }

	    //If list is empty (only dummy nodes), create new node
	    if (size == 0) {
	        Node newNode = new Node();
	        newNode.data[0] = item;
	        newNode.count = 1;

	        //Link newNode between head and tail
	        newNode.previous = head;
	        newNode.next = tail;
	        head.next = newNode;
	        tail.previous = newNode;

	        size++;
	        return true;
	    }

	    //Otherwise, add to last node before tail
	    Node lastNode = tail.previous;

	    if (lastNode.count < nodeSize) {
	    	
	        // Add to end of last node
	        lastNode.data[lastNode.count++] = item;
	        
	    } else { //If node is full, create new node and insert before tail
	    	
	        Node newNode = new Node();
	        
	        newNode.data[0] = item;
	        newNode.count = 1;

	        newNode.previous = lastNode;
	        newNode.next = tail;
	        
	        lastNode.next = newNode;
	        
	        tail.previous = newNode;
	    }

	    size++;
	    return true;
  }
  
  /*
   * We can use add(E item) 
   */
  @Override
  public void add(int pos, E item) {
	  
	  //Get our error catching out of the way
      if (item == null) {
          throw new NullPointerException("Cannot add null item");
      }

      if (pos < 0 || pos > size) {
          throw new IndexOutOfBoundsException("Index out of bounds: " + pos);
      }

      //Append at the end
      if (pos == size) {
          add(item);
          return;
      }

      //Locating node and offset
      Node current = head.next;
      int index = pos;

      while (current != tail && index >= current.count) {
          index -= current.count;
          current = current.next;
      }

      //If we have room in the node
      if (current.count < nodeSize) {
    	  
    	  //Shift elements over
          for (int i = current.count; i > index; i--) {
              current.data[i] = current.data[i - 1];
          }
          
          current.data[index] = item;
          current.count++;
          
      } else {
    	  
          //If node is full, we split
          Node newNode = new Node();
          int mid = nodeSize / 2;
          int moveCount = nodeSize - mid;

          //Move second half of split to new node
          for (int i = 0; i < moveCount; i++) {
              newNode.data[i] = current.data[mid + i];
              newNode.count++;
              current.data[mid + i] = null;
          }
          
          current.count = mid;

          //Insert newNode after current
          newNode.next = current.next;
          newNode.previous = current;
          current.next.previous = newNode;
          current.next = newNode;

          //Recalculate index relative to split
          if (index <= current.count) {
        	  
              //Insert in current node
              for (int i = current.count; i > index; i--) {
                  current.data[i] = current.data[i - 1];
              }
              
              current.data[index] = item;
              current.count++;
              
          } else {
        	  
              //Insert into newNode
              int newIndex = index - current.count;
              
              for (int i = newNode.count; i > newIndex; i--) {
                  newNode.data[i] = newNode.data[i - 1];
              }
              
              newNode.data[newIndex] = item;
              newNode.count++;
              
          }
      }
      size++;
  }

	@Override
	public E remove(int pos) {
		
		//Out of bounds error
		if (pos < 0 || pos >= size) {
			throw new IndexOutOfBoundsException("Invalid position: " + pos);
		}

		//Locate node and offset
		Node current = head.next;
		int index = pos;

		//Search up to the tail
		while (current != tail) {
			
			if (index < current.count) {
				break;
			}
			
			index -= current.count;
			current = current.next;
		}

		//Element to remove
		E removed = current.data[index];

		//Shift elements left after removing element 
		for (int i = index; i < current.count - 1; i++) {
			current.data[i] = current.data[i + 1];
		}
		
		current.data[current.count - 1] = null;
		current.count--;
		size--;

		//Remove node before tail if empty
		if (current == tail.previous && current.count == 0) {
			current.previous.next = tail;
			tail.previous = current.previous;
			return removed;
		}

		//If current node is not tail and underfilled, check for merging
		if (current != tail.previous && current.count < nodeSize / 2) {
			Node next = current.next;

			if (next != tail) {
				
				if (next.count > nodeSize / 2) {
					
					//Mini-merge: move first item from next to current
					current.data[current.count++] = next.data[0];

					//Shift next node's elements to the left
					for (int i = 0; i < next.count - 1; i++) {
						next.data[i] = next.data[i + 1];
					}
					
					next.data[--next.count] = null;
					
				} else {
					
					//Full merge: move all items from next to current
					for (int i = 0; i < next.count; i++) {
						current.data[current.count++] = next.data[i];
						next.data[i] = null;
					}

					//Get rid of next node
					current.next = next.next;
					
					if (next.next != null) {
						next.next.previous = current;
					}

					//Update tail pointer if we did any merging
					if (next == tail.previous) {
						tail.previous = current;
					}
				}
			}
		}

		return removed;
	}



  /**
   * Sort all elements in the stout list in the NON-DECREASING order. You may do the following. 
   * Traverse the list and copy its elements into an array, deleting every visited node along 
   * the way.  Then, sort the array by calling the insertionSort() method.  (Note that sorting 
   * efficiency is not a concern for this project.)  Finally, copy all elements from the array 
   * back to the stout list, creating new nodes for storage. After sorting, all nodes but 
   * (possibly) the last one must be full of elements.  
   *  
   * Comparator<E> must have been implemented for calling insertionSort().    
   */
  public void sort()
  {
	   if (size == 0) return;

	    //Copy elements into array and delete nodes
	    @SuppressWarnings("unchecked") //Gets rid of the generic's warning
	    E[] temp = (E[]) new Comparable[size];
	    
	    int index = 0;
	    Node current = head.next; //skip dummy head node

	    while (current != tail) {
	    	
	        for (int i = 0; i < current.count; i++) {
	            temp[index++] = current.data[i];
	        }
	        
	        //Delete the current node as we go
	        Node next = current.next;
	        current.previous = null;
	        current.next = null;
	        current = next;
	    }

	    //Disconnect head and tail
	    head.next = tail;
	    tail.previous = head;
	    size = 0;

	    //Sort using insertionSort with Comparator
	    insertionSort(temp, Comparator.naturalOrder());

	    //Fill our nodes with sorted data
	    current = new Node();
	    head.next = current;
	    current.previous = head;

	    for (int i = 0; i < temp.length; i++) {
	    	
	        if (current.count == nodeSize) {
	            Node newNode = new Node();
	            current.next = newNode;
	            newNode.previous = current;
	            current = newNode;
	        }
	        
	        current.data[current.count++] = temp[i];
	        size++;
	    }

	    //Connect last node to tail
	    current.next = tail;
	    tail.previous = current;
  }
  
  /**
   * Sort all elements in the stout list in the NON-INCREASING order. Call the bubbleSort()
   * method.  After sorting, all but (possibly) the last nodes must be filled with elements.  
   *  
   * Comparable<? super E> must be implemented for calling bubbleSort(). 
   */
	public void sortReverse() {
	    if (size == 0) return;

	    //Copy elements into an array and clear nodes
	    @SuppressWarnings("unchecked")
	    E[] temp = (E[]) new Comparable[size];
	    
	    int index = 0;
	    Node current = head.next; // skip dummy head

	    while (current != tail) {
	    	
	        for (int i = 0; i < current.count; i++) {
	            temp[index++] = current.data[i];
	        }
	        
	        //Drop the current node
	        Node next = current.next;
	        current.previous = null;
	        current.next = null;
	        current = next;
	    }

	    //Disconnect head and tail
	    head.next = tail;
	    tail.previous = head;
	    size = 0;

	    //Sort array in NON-INCREASING order
	    bubbleSort(temp);

	    //Rebuild list with full nodes
	    current = new Node();
	    
	    head.next = current;
	    current.previous = head;

	    for (int i = 0; i < temp.length; i++) {
	    	
	        if (current.count == nodeSize) {
	            Node newNode = new Node();
	            current.next = newNode;
	            newNode.previous = current;
	            current = newNode;
	        }
	        
	        current.data[current.count++] = temp[i];
	        size++;
	    }

	    //Attach last node to tail
	    current.next = tail;
	    tail.previous = current;
	}
  
  /*
   * iterator only allows for forward movement/actions
   */
  @Override
  public Iterator<E> iterator()
  {
    return new StoutListIterator(0);
  }

  /*
   * ListIterator allows for forward and backward movement/actions  
   */
  @Override
  public ListIterator<E> listIterator()
  {
    return new StoutListIterator(0);
  }

  @Override
  public ListIterator<E> listIterator(int index)
  {
    if (index < 0 || index > size()) {
    	throw new IndexOutOfBoundsException("Index: " + index + " is out of bounds.");
    }
    return new StoutListIterator(index);
  }
  
  /**
   * Returns a string representation of this list showing
   * the internal structure of the nodes.
   */
  public String toStringInternal()
  {
    return toStringInternal(null);
  }

  /**
   * Returns a string representation of this list showing the internal
   * structure of the nodes and the position of the iterator.
   *
   * @param iter
   *            an iterator for this list
   */
  public String toStringInternal(ListIterator<E> iter) 
  {
      int count = 0;
      int position = -1;
      if (iter != null) {
          position = iter.nextIndex();
      }

      StringBuilder sb = new StringBuilder();
      sb.append('[');
      Node current = head.next;
      while (current != tail) {
          sb.append('(');
          E data = current.data[0];
          if (data == null) {
              sb.append("-");
          } else {
              if (position == count) {
                  sb.append("| ");
                  position = -1;
              }
              sb.append(data.toString());
              ++count;
          }

          for (int i = 1; i < nodeSize; ++i) {
             sb.append(", ");
              data = current.data[i];
              if (data == null) {
                  sb.append("-");
              } else {
                  if (position == count) {
                      sb.append("| ");
                      position = -1;
                  }
                  sb.append(data.toString());
                  ++count;

                  // iterator at end
                  if (position == size && count == size) {
                      sb.append(" |");
                      position = -1;
                  }
             }
          }
          sb.append(')');
          current = current.next;
          if (current != tail)
              sb.append(", ");
      }
      sb.append("]");
      return sb.toString();
  }

  /**
   * Node type for this list.  Each node holds a maximum
   * of nodeSize elements in an array.  Empty slots
   * are null.
   */
  private class Node
  {
    /**
     * Array of actual data elements.
     */
    // Unchecked warning unavoidable.
    public E[] data = (E[]) new Comparable[nodeSize];
    
    /**
     * Link to next node.
     */
    public Node next;
    
    /**
     * Link to previous node;
     */
    public Node previous;
    
    /**
     * Index of the next available offset in this node, also 
     * equal to the number of elements in this node.
     */
    public int count;

    /**
     * Adds an item to this node at the first available offset.
     * Precondition: count < nodeSize
     * @param item element to be added
     */
    
    void addItem(E item)
    {
      if (count >= nodeSize)
      {
        return;
      }
      data[count++] = item;
      //useful for debugging
      //      System.out.println("Added " + item.toString() + " at index " + count + " to node "  + Arrays.toString(data));
    }
  
    /**
     * Adds an item to this node at the indicated offset, shifting
     * elements to the right as necessary.
     * 
     * Precondition: count < nodeSize
     * @param offset array index at which to put the new element
     * @param item element to be added
     */
    void addItem(int offset, E item)
    {
      if (count >= nodeSize)
      {
    	  return;
      }
      for (int i = count - 1; i >= offset; --i)
      {
        data[i + 1] = data[i];
      }
      ++count;
      data[offset] = item;
      //useful for debugging 
//      System.out.println("Added " + item.toString() + " at index " + offset + " to node: "  + Arrays.toString(data));
    }

    /**
     * Deletes an element from this node at the indicated offset, 
     * shifting elements left as necessary.
     * Precondition: 0 <= offset < count
     * @param offset
     */
    void removeItem(int offset)
    {
    	
      E item = data[offset];
      
      for (int i = offset + 1; i < nodeSize; ++i) {
        data[i - 1] = data[i];
      }
      
      data[count - 1] = null;
      --count;
    }    
  }

  private class StoutListIterator implements ListIterator<E>
  {
	// constants you possibly use ...   
	// instance variables ... 
	  private Node currentNode;
	  private Node lastReturnedNode = null;
	  
	  private int position;
	  private int offset;
	  private int lastReturnedOffset = -1;
	  
	  private boolean canSet = false;
	  private boolean lastMoveWasNext = true;
	  
	  
    /**
     * Default constructor 
     */
	  
    public StoutListIterator()
    {

    	this.position = 0;		//We'll start at the beginning of a list
    	this.offset = 0;		//Index counter of each node
    	this.currentNode = head;
    }

    /**
     * Constructor finds node at a given position.
     * @param pos
     */

	public StoutListIterator(int pos) {
		// Position will indicate where the "cursor" will be in the list
		this.position = pos;

		// We start at the head and count until we reach pos
		this.currentNode = head;

		/*
		 * While loop begins our search for the position as long as the list is not
		 * empty or past the given position. Finds position by adding up elements, then
		 * pinpointing position between sum values.
		 */
		int index = 0;
		while (currentNode != null && index + currentNode.count <= position) {
			index += currentNode.count;
			currentNode = currentNode.next;
		}

		// Update offset
		this.offset = position - index;

	}
    
    /**
     * size is total number of elements in a Node
     */
    @Override
    public boolean hasNext()
    {
    	return position < StoutList.this.size;
    }

	@Override
	public E next() {
		
		if (!hasNext()) {
			throw new NoSuchElementException("No more elements.");
		}

		//Move to next non-empty node if needed
		while (offset >= currentNode.count) {
			currentNode = currentNode.next;
			offset = 0;
		}

		E item = currentNode.data[offset];
		
		lastReturnedNode = currentNode;
		lastReturnedOffset = offset;
		
		offset++;
		position++;
		canSet = true;
		lastMoveWasNext = true;

		return item;

	}

    @Override
	public void remove() {
    	
		if (!canSet || lastReturnedNode == null || lastReturnedOffset == -1) {
			throw new IllegalStateException("remove() can only be called after next() or previous()");
		}
		
	    //Logical position
	    int logicalPos = 0;
	    Node n = head.next;

	    while (n != lastReturnedNode) {
	        logicalPos += n.count;
	        n = n.next;
	    }
	    
	    logicalPos += lastReturnedOffset;

		//Remove element from the StoutList at logical position
		StoutList.this.remove(logicalPos);

		//Adjust iterator position
	    if (lastMoveWasNext) {
	        position--;
	        offset--;
	    }

	    //Reset states
	    canSet = false;
	    lastReturnedNode = null;
	    lastReturnedOffset = -1;
	}

    @Override
    public int nextIndex() {
        return position;
    }

    @Override
    public int previousIndex() {
        return position - 1;
    }

    @Override
    public boolean hasPrevious() {
        return position > 0;
    }

    @Override
    public E previous() {
    	
        if (!hasPrevious()) {
        	throw new NoSuchElementException();
        }

        if (offset == 0) {
            currentNode = currentNode.previous;
            offset = currentNode.count;
        }

        offset--;
        position--;

        E item = currentNode.data[offset];
        
        lastReturnedNode = currentNode;
        lastReturnedOffset = offset;
        
        canSet = true;
        lastMoveWasNext = false;
        
        return item;
    }

	@Override
	public void set(E e) {
		
	    if (!canSet) {
	        throw new IllegalStateException("set() cannot be called before next()/previous()");
	    }

	    if (e == null) {
	        throw new NullPointerException("Cannot set null values");
	    }

	    lastReturnedNode.data[lastReturnedOffset] = e;
	    canSet = false;
	}

	@Override
	public void add(E e) {
		
	    if (e == null) {
	        throw new NullPointerException("Cannot add null element");
	    }
	    
	    //Insert at current position where iterator is logically pointing
	    StoutList.this.add(position, e);

	    //Position needs to advance after adding
	    position++;

	    //Reset offset and currentNode
	    resetIterator();

	    //After calling add(), you can't call set() until calling next() OR previous() again
	    canSet = false;
	}		
	
	/*
	 * Helper method for resetting cursors/iterators for safety
	 */
	private void resetIterator() {
		
	    currentNode = head;
	    int pos = position;
	    offset = 0;
	    
	    //Walk to the node and offset corresponding to position
	    while (currentNode != null && pos >= currentNode.count) {
	        pos -= currentNode.count;
	        currentNode = currentNode.next;
	    }
	    
	    offset = pos;
	}
 }

	/**
	 * Sort an array arr[] using the insertion sort algorithm in the NON-DECREASING
	 * order.
	 * 
	 * @param arr  array storing elements from the list
	 * @param comp comparator used in sorting
	 */
	private void insertionSort(E[] arr, Comparator<? super E> comp) {
		
		for (int i = 1; i < arr.length; i++) {
			E key = arr[i];
			int j = i - 1;

			//Elements > key get shifted to the right
			while (j >= 0 && comp.compare(arr[j], key) > 0) {
				arr[j + 1] = arr[j];
				j--;
			}

			arr[j + 1] = key;
		}
	}
  
  /**
   * Sort arr[] using the bubble sort algorithm in the NON-INCREASING order. For a 
   * description of bubble sort please refer to Section 6.1 in the project description. 
   * You must use the compareTo() method from an implementation of the Comparable 
   * interface by the class E or ? super E. 
   * @param arr  array holding elements from the list
   */
	private void bubbleSort(E[] arr) {
		
	    int n = arr.length;
	    boolean swapped;

	    for (int i = 0; i < n - 1; i++) {
	        swapped = false;

	        for (int j = 0; j < n - i - 1; j++) {
	        	
	            // Compare in NON-INCREASING order
	            if (((Comparable<? super E>) arr[j]).compareTo(arr[j + 1]) < 0) {
	            	
	                // Swap arr[j] and arr[j + 1]
	                E temp = arr[j];
	                arr[j] = arr[j + 1];
	                arr[j + 1] = temp;
	                swapped = true;
	            }
	        }

	        if (!swapped) break;
	    }
	}

}