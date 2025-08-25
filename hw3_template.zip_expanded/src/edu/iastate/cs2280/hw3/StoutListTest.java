package edu.iastate.cs2280.hw3;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ListIterator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StoutListTest {
	/*
	@Test
	void testStoutListDefault() {
		StoutList<String> list = new StoutList<String>();
		list.add("Default");
		System.out.println(list.toStringInternal(null));
	}
	
	@Test
	void testStoutListCustom() {
		StoutList<String> list = new StoutList<>(4);
		list.add("A");
		System.out.println(list.toStringInternal(null));  // Should show (A, -, -, -)
	}
	
	@Test
	void testAddandToStringInternal() {
		StoutList<String> list = new StoutList<>(4);
		list.add("A");
		list.add("B");
		list.add("C");
		System.out.println(list.toStringInternal(null));  // Should show (A, B, C, -)
	}
	
	@Test
	void testNodeOverflow() {
		StoutList<String> list = new StoutList<String>(4);
		list.add("A");
		list.add("B");
		list.add("C");
		list.add("D");
		list.add("E");
		
		System.out.println(list.toStringInternal(null));  //Should print [(A, B, C, D), (E, -, -, -)]
	}
	*/
	
    private StoutList<String> list;

    @BeforeEach
    public void setUp() {
        list = new StoutList<>(4); // Change node size as needed
    }

    // --- Basic Operations ---

    @Test
    public void testAddToEnd() {
        list.add("A");
        list.add("B");
        assertEquals("[(A, B, -, -)]", list.toStringInternal());
    }

    @Test
    public void testAddAtIndex() {
        list.add("A");
        list.add("C");
        list.add(1, "B");
        assertEquals("[(A, B, C, -)]", list.toStringInternal());
    }

    @Test
    public void testAddWithSplit() {
        list.add("A");
        list.add("B");
        list.add("C");
        list.add("D");
        list.add("E"); // Should cause new node
        assertEquals("[(A, B, C, D), (E, -, -, -)]", list.toStringInternal());
    }

    // --- Remove Operations ---

    @Test
    public void testRemoveFromBeginning() {
        list.add("A");
        list.add("B");
        list.remove(0);
        assertEquals("[(B, -, -, -)]", list.toStringInternal());
    }

    @Test
    public void testRemoveFromMiddle() {
        list.add("A");
        list.add("B");
        list.add("C");
        list.remove(1);
        assertEquals("[(A, C, -, -)]", list.toStringInternal());
    }

    @Test
    public void testRemoveCausingMerge() {
        list.add("A");
        list.add("B");
        list.add("C");
        list.add("D");
        list.add("E");
        list.remove(3); // Remove "D"
        assertEquals("[A, B, C, E]", list.toString());
    }

    @Test
    public void testRemoveLastNode() {
        list.add("A");
        list.remove(0);
        assertEquals("[]", list.toString());
    }

    // --- Sort ---

    @Test
    public void testSortAscending() {
        list.add("D");
        list.add("A");
        list.add("C");
        list.add("B");
        list.sort();
        assertEquals("[A, B, C, D]", list.toString());
    }

    @Test
    public void testSortDescending() {
        list.add("D");
        list.add("A");
        list.add("C");
        list.add("B");
        list.sortReverse();
        assertEquals("[D, C, B, A]", list.toString());
    }

    @Test
    public void testSortEmpty() {
        list.sort();
        assertEquals("[]", list.toString());
    }

    // --- Edge Cases ---

    @Test
    public void testAddNull() {
        assertThrows(NullPointerException.class, () -> list.add(null));
    }

    @Test
    public void testAddNullAtIndex() {
        list.add("A");
        assertThrows(NullPointerException.class, () -> list.add(0, null));
    }

    @Test
    public void testRemoveFromEmptyList() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(0));
    }

    @Test
    public void testAddInvalidIndex() {
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(5, "A"));
    }

    // --- Node Boundary Behavior ---

    @Test
    public void testFillNodeExactly() {
        list.add("A");
        list.add("B");
        list.add("C");
        list.add("D");
        assertEquals("[A, B, C, D]", list.toString());
    }
    
    @Test
    public void testFillNodeExactlyInternal() {
        list.add("A");
        list.add("B");
        list.add("C");
        list.add("D");
        assertEquals("[(A, B, C, D)]", list.toStringInternal());
    }

    @Test
    public void testMultipleNodeCreation() {
        for (int i = 0; i < 9; i++) {
            list.add("X" + i);
        }
        assertTrue(list.toStringInternal().contains("X0"));
        assertTrue(list.toStringInternal().contains("X8"));
        assertEquals(9, list.size());
    }
    
}
