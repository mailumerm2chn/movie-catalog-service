package io.capgemini.movie_catalog_service.models;

public class CatalogItem {

	private String name;
	private String desc;
	private int id;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDesc() {
		return desc;
	}

	public void setDesc(String desc) {
		this.desc = desc;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public CatalogItem(String name, String desc, int id) {
		super();
		this.name = name;
		this.desc = desc;
		this.id = id;
	}

}
