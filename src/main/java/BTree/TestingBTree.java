package BTree;

public class TestingBTree {
	private static class Node {
		int[] keys;
		int[] values;
		Node[] children;
		int keyCount;
		boolean isLeaf;

		Node(boolean isLeaf, int t) {
			this.isLeaf = isLeaf;
			this.keys = new int[2 * t - 1];
			this.values = new int[2 * t - 1];
			this.children = new Node[2 * t];
			this.keyCount = 0;
		}
	}

	private Node root;
	private final int t;
	private long operationCount;

	public TestingBTree(int degree) {
		this.t = degree;
		this.root = new Node(true, t);
		this.operationCount = 0;
	}

	public void insert(int key, int value) {
		operationCount++;
		Node r = root;
		if (r.keyCount == 2 * t - 1) {
			Node newRoot = new Node(false, t);
			newRoot.children[0] = r;
			splitChild(newRoot, 0, r);
			root = newRoot;
			insertNonFull(root, key, value);
		} else {
			insertNonFull(r, key, value);
		}
	}

	private void insertNonFull(Node node, int key, int value) {
		operationCount++;
		int i = node.keyCount - 1;

		if (node.isLeaf) {
			while (i >= 0 && node.keys[i] > key) {
				operationCount++;
				node.keys[i + 1] = node.keys[i];
				node.values[i + 1] = node.values[i];
				i--;
			}
			node.keys[i + 1] = key;
			node.values[i + 1] = value;
			node.keyCount++;
		} else {
			while (i >= 0 && node.keys[i] > key) {
				operationCount++;
				i--;
			}
			i++;
			if (node.children[i].keyCount == 2 * t - 1) {
				splitChild(node, i, node.children[i]);
				if (node.keys[i] < key) {
					i++;
				}
			}
			insertNonFull(node.children[i], key, value);
		}
	}

	private void splitChild(Node parent, int index, Node child) {
		operationCount++;
		Node newChild = new Node(child.isLeaf, t);
		newChild.keyCount = t - 1;

		for (int i = 0; i < t - 1; i++) {
			operationCount++;
			newChild.keys[i] = child.keys[i + t];
			newChild.values[i] = child.values[i + t];
		}

		if (!child.isLeaf) {
			for (int i = 0; i < t; i++) {
				operationCount++;
				newChild.children[i] = child.children[i + t];
			}
		}

		child.keyCount = t - 1;

		for (int i = parent.keyCount; i > index; i--) {
			operationCount++;
			parent.children[i + 1] = parent.children[i];
		}
		parent.children[index + 1] = newChild;

		for (int i = parent.keyCount - 1; i >= index; i--) {
			operationCount++;
			parent.keys[i + 1] = parent.keys[i];
			parent.values[i + 1] = parent.values[i];
		}

		parent.keys[index] = child.keys[t - 1];
		parent.values[index] = child.values[t - 1];
		parent.keyCount++;
	}

	public boolean search(int key) {
		operationCount++;
		return search(root, key);
	}

	private boolean search(Node node, int key) {
		operationCount++;
		int i = 0;
		while (i < node.keyCount && node.keys[i] < key) {
			operationCount++;
			i++;
		}

		if (i < node.keyCount && node.keys[i] == key) {
			return true;
		}

		if (node.isLeaf) {
			return false;
		}

		return search(node.children[i], key);
	}

	public void delete(int key) {
		operationCount++;
		delete(root, key);
		if (root.keyCount == 0 && !root.isLeaf) {
			root = root.children[0];
		}
	}

	private void delete(Node node, int key) {
		operationCount++;
		int idx = findKey(node, key);

		if (idx < node.keyCount && node.keys[idx] == key) {
			if (node.isLeaf) {
				removeFromLeaf(node, idx);
			} else {
				removeFromNonLeaf(node, idx);
			}
		} else {
			if (node.isLeaf) {
				return;
			}

			boolean flag = (idx == node.keyCount);
			if (node.children[idx].keyCount < t) {
				fill(node, idx);
			}
			if (flag && idx > node.keyCount) {
				delete(node.children[idx - 1], key);
			} else {
				delete(node.children[idx], key);
			}
		}
	}

	private int findKey(Node node, int key) {
		operationCount++;
		int idx = 0;
		while (idx < node.keyCount && node.keys[idx] < key) {
			operationCount++;
			idx++;
		}
		return idx;
	}

	private void removeFromLeaf(Node node, int idx) {
		operationCount++;
		for (int i = idx + 1; i < node.keyCount; i++) {
			operationCount++;
			node.keys[i - 1] = node.keys[i];
			node.values[i - 1] = node.values[i];
		}
		node.keyCount--;
	}

	private void removeFromNonLeaf(Node node, int idx) {
		operationCount++;
		int key = node.keys[idx];

		if (node.children[idx].keyCount >= t) {
			int pred = getPredecessor(node.children[idx]);
			node.keys[idx] = pred;
			delete(node.children[idx], pred);
		} else if (node.children[idx + 1].keyCount >= t) {
			int succ = getSuccessor(node.children[idx + 1]);
			node.keys[idx] = succ;
			delete(node.children[idx + 1], succ);
		} else {
			merge(node, idx);
			delete(node.children[idx], key);
		}
	}

	private int getPredecessor(Node node) {
		operationCount++;
		while (!node.isLeaf) {
			operationCount++;
			node = node.children[node.keyCount];
		}
		return node.keys[node.keyCount - 1];
	}

	private int getSuccessor(Node node) {
		operationCount++;
		while (!node.isLeaf) {
			operationCount++;
			node = node.children[0];
		}
		return node.keys[0];
	}

	private void fill(Node node, int idx) {
		operationCount++;
		if (idx != 0 && node.children[idx - 1].keyCount >= t) {
			borrowFromPrev(node, idx);
		} else if (idx != node.keyCount && node.children[idx + 1].keyCount >= t) {
			borrowFromNext(node, idx);
		} else {
			if (idx != node.keyCount) {
				merge(node, idx);
			} else {
				merge(node, idx - 1);
			}
		}
	}

	private void borrowFromPrev(Node node, int idx) {
		operationCount++;
		Node child = node.children[idx];
		Node sibling = node.children[idx - 1];

		for (int i = child.keyCount - 1; i >= 0; i--) {
			operationCount++;
			child.keys[i + 1] = child.keys[i];
			child.values[i + 1] = child.values[i];
		}

		if (!child.isLeaf) {
			for (int i = child.keyCount; i >= 0; i--) {
				operationCount++;
				child.children[i + 1] = child.children[i];
			}
		}

		child.keys[0] = node.keys[idx - 1];
		child.values[0] = node.values[idx - 1];

		if (!child.isLeaf) {
			child.children[0] = sibling.children[sibling.keyCount];
		}

		node.keys[idx - 1] = sibling.keys[sibling.keyCount - 1];
		node.values[idx - 1] = sibling.values[sibling.keyCount - 1];

		child.keyCount++;
		sibling.keyCount--;
	}

	private void borrowFromNext(Node node, int idx) {
		operationCount++;
		Node child = node.children[idx];
		Node sibling = node.children[idx + 1];

		child.keys[child.keyCount] = node.keys[idx];
		child.values[child.keyCount] = node.values[idx];

		if (!child.isLeaf) {
			child.children[child.keyCount + 1] = sibling.children[0];
		}

		node.keys[idx] = sibling.keys[0];
		node.values[idx] = sibling.values[0];

		for (int i = 1; i < sibling.keyCount; i++) {
			operationCount++;
			sibling.keys[i - 1] = sibling.keys[i];
			sibling.values[i - 1] = sibling.values[i];
		}

		if (!sibling.isLeaf) {
			for (int i = 1; i <= sibling.keyCount; i++) {
				operationCount++;
				sibling.children[i - 1] = sibling.children[i];
			}
		}

		child.keyCount++;
		sibling.keyCount--;
	}

	private void merge(Node node, int idx) {
		operationCount++;
		Node child = node.children[idx];
		Node sibling = node.children[idx + 1];

		child.keys[t - 1] = node.keys[idx];
		child.values[t - 1] = node.values[idx];

		for (int i = 0; i < sibling.keyCount; i++) {
			operationCount++;
			child.keys[i + t] = sibling.keys[i];
			child.values[i + t] = sibling.values[i];
		}

		if (!child.isLeaf) {
			for (int i = 0; i <= sibling.keyCount; i++) {
				operationCount++;
				child.children[i + t] = sibling.children[i];
			}
		}

		for (int i = idx + 1; i < node.keyCount; i++) {
			operationCount++;
			node.keys[i - 1] = node.keys[i];
			node.values[i - 1] = node.values[i];
			node.children[i] = node.children[i + 1];
		}

		child.keyCount += sibling.keyCount + 1;
		node.keyCount--;
	}

	public void resetOperations() {
		this.operationCount = 0;
	}

	public long getOperationCount() {
		return operationCount;
	}
}
