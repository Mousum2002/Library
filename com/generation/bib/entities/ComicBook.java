package com.generation.bib.entities;

public class ComicBook extends Book
{
	// TODO
	/*
	 * 
	 * Un fumetto deve avere un id un isbn che potrebbe funzionare molto bene come
	 * nome del file un titolo il numero di pagine lo scrittore il disegnatore il
	 * prezzo il genere la quantitÃ in magazzino colori o b/n
	 * 
	 * sarebbe carino rifiutarsi di salvare un libro che non sia valido
	 * 
	 * 
	 * 
	 * 
	 * 
	 */
	private boolean isColor;

	public void setColor(boolean isColor)
	{ this.isColor = isColor; }

	public boolean GetColor()
	{
		return this.isColor;
	}

	public void setParseis_color(String color)
	{ this.isColor = color.equalsIgnoreCase("true"); }

	@Override
	public boolean isValid()
	{ return super.isValid() && (this.isColor == true || this.isColor == false); }

}
