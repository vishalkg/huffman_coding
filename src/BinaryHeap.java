class BinaryHeap {

	private Node[] data;
	private int heap_size;
	
	/** Constructor **/
	public BinaryHeap(int num_nodes){
		data = new Node[num_nodes];
		heap_size = 0;
	}

	public int getSize() { return heap_size; }
	
	public boolean is_empty() {
		return (heap_size == 0);
	}
	
	
	public Node get_root(){
		if (is_empty())
			return null;
		else
			return data[0];
	}
	
	public Node get_data(int node_index){
		if (is_empty())
			return null;
		else
			return data[node_index];
	}
	
	public void insert(Node node){
		if (heap_size==data.length)
			System.out.println("Size Overflow");
		else{
			heap_size++;
			data[heap_size-1] = node;
			manage_heap_upwards(heap_size-1);
		}
	}
	
	public Node del_min(){	
		if (is_empty())
			return null;
		else{
			Node min_node = data[0];
			data[0] = data[heap_size-1];
			heap_size--;
			if (heap_size>0)
				manage_heap_downwards(0);
			return min_node;
		}
	}
	
	private void manage_heap_upwards(int node_index){
		while (node_index != 0) {
			int parent_index = get_parent_index(node_index);
			if (data[parent_index].get_freq() > data[node_index].get_freq()){
				Node temp = data[parent_index];
				data[parent_index] = data[node_index];
				data[node_index] = temp;
				node_index = parent_index;
			} else {
				break;
			}
		}
	}
	
	private void manage_heap_downwards(int node_index){
		while (true) {
			int l_index = get_left_child_index(node_index);
			int r_index = get_right_child_index(node_index);
			int min_index;
			if (r_index>=heap_size){
				if (l_index>=heap_size)
					break;
				else
					min_index = l_index;
			}
			else {
				if (data[l_index].get_freq() <= data[r_index].get_freq())
					min_index = l_index;
				else
					min_index = r_index;
			}
			if (data[node_index].get_freq() > data[min_index].get_freq()){
				Node temp = data[min_index];
				data[min_index] = data[node_index];
				data[node_index] = temp;
				node_index = min_index;
			} else {
				break;
			}
		}
	}
		
	
	private int get_left_child_index(int node_index){
		return 2*node_index+1;
	}
	
	private int get_right_child_index(int node_index){
		return 2*node_index+2;
	}
	
	private int get_parent_index(int node_index){
		return (node_index-1)/2;
	}

}
