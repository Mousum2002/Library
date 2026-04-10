package com.generation.bib.entities;

public class Programing extends Book
{
	private boolean isjava;

	public boolean getIsjava()
	{ return isjava; }

	public void setIsjava(boolean isjava)
	{ this.isjava = isjava; }

	public void setParseisjava(String java)
	{ this.isjava = java.equalsIgnoreCase("true"); }

}
