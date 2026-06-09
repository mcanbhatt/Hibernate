package com.epam.hibernate.entity.inheritance.tableperclass;

public class Singletone {

	public static void main(String[] args) {
		SingletoneTest1 instance1 = SingletoneTest1.getInstance();
		SingletoneTest1 instance2 = SingletoneTest1.getInstance();
		
		System.out.println("Are both instances the same? " + (instance1 == instance2)); // Should print true
		
		//SingletoneTest1.Holder holderInstance1 = new SingletoneTest1.Holder();
	}
	
}


class SingletoneTest1 {
	private SingletoneTest1() {
	}
	
	
	private static class Holder {
		private static final SingletoneTest1 INSTANCE = new SingletoneTest1();
	}
	
	public static SingletoneTest1 getInstance() {
		return Holder.INSTANCE;
	}
	
}
