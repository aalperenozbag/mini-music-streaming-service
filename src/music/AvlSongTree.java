package music;

import java.util.function.Consumer;

final class AvlSongTree {
    static final class Key implements Comparable<Key> {
        final String group;
        final long plays;
        final int id;

        Key(String group, long plays, int id) {
            this.group = group;
            this.plays = plays;
            this.id = id;
        }

        @Override
        public int compareTo(Key other) {
            int order = group.compareTo(other.group);
            if (order == 0) {
                order = Long.compare(other.plays, plays);
            }
            if (order == 0) {
                order = Integer.compare(id, other.id);
            }
            return order;
        }
    }

    private static final class Node {
        Key key;
        Song song;
        Node left;
        Node right;
        int height = 1;

        Node(Key key, Song song) {
            this.key = key;
            this.song = song;
        }
    }

    private Node root;

    void add(Key key, Song song) {
        root = add(root, key, song);
    }

    void remove(Key key) {
        root = remove(root, key);
    }

    int show(String group, boolean prefix, int limit, Consumer<Song> output) {
        return collect(root, group, prefix, limit, output);
    }

    private Node add(Node node, Key key, Song song) {
        if (node == null) {
            return new Node(key, song);
        }
        if (key.compareTo(node.key) < 0) {
            node.left = add(node.left, key, song);
        } else {
            node.right = add(node.right, key, song);
        }
        return balance(node);
    }

    private Node remove(Node node, Key key) {
        if (node == null) {
            return null;
        }
        int order = key.compareTo(node.key);
        if (order < 0) {
            node.left = remove(node.left, key);
        } else if (order > 0) {
            node.right = remove(node.right, key);
        } else {
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            Node successor = node.right;
            while (successor.left != null) {
                successor = successor.left;
            }
            node.key = successor.key;
            node.song = successor.song;
            node.right = remove(node.right, successor.key);
        }
        return balance(node);
    }

    // Inorder visits matching nodes in key order and skips unrelated branches.
    private int collect(Node node, String group, boolean prefix, int limit,
                        Consumer<Song> output) {
        if (node == null || limit == 0) {
            return 0;
        }
        int order = node.key.group.compareTo(group);
        if (prefix && node.key.group.startsWith(group)) {
            order = 0;
        }
        if (order < 0) {
            return collect(node.right, group, prefix, limit, output);
        }
        if (order > 0) {
            return collect(node.left, group, prefix, limit, output);
        }
        int count = collect(node.left, group, prefix, limit, output);
        if (count == limit) {
            return count;
        }
        output.accept(node.song);
        count++;
        return count + collect(node.right, group, prefix, limit - count, output);
    }

    private static int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private static void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private static Node balance(Node node) {
        updateHeight(node);
        int difference = height(node.left) - height(node.right);
        if (difference > 1) {
            if (height(node.left.right) > height(node.left.left)) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (difference < -1) {
            if (height(node.right.left) > height(node.right.right)) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    private static Node rotateLeft(Node node) {
        Node newRoot = node.right;
        node.right = newRoot.left;
        newRoot.left = node;
        updateHeight(node);
        updateHeight(newRoot);
        return newRoot;
    }

    private static Node rotateRight(Node node) {
        Node newRoot = node.left;
        node.left = newRoot.right;
        newRoot.right = node;
        updateHeight(node);
        updateHeight(newRoot);
        return newRoot;
    }
}
