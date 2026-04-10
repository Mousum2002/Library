package com.generation.bib.entities;

import java.math.BigDecimal;

public class Book
{
	// TODO
	/*
	 * 
	 * Un libro deve avere un id un isbn che potrebbe funzionare molto bene come
	 * nome del file un titolo il numero di pagine lo scrittore il prezzo la
	 * quantitÃ in magazzino il genere
	 * 
	 * sarebbe carino rifiutarsi di salvare un libro che non sia valido
	 * 
	 */

	private String id, isbn, title, author;
	private int pages, stock;
	private BigDecimal price;
	private genereLibro genre;

	public String getId()
	{ return id; }

	public void setId(String id)
	{ this.id = id; }

	public String getIsbn()
	{ return isbn; }

	public void setIsbn(String isbn)
	{ this.isbn = isbn; }

	public String getTitle()
	{ return title; }

	public void setTitle(String title)
	{ this.title = title; }

	public String getAuthor()
	{ return author; }

	public void setAuthor(String author)
	{ this.author = author; }

	public genereLibro getGenre()
	{ return genre; }

	public void setGenre(genereLibro genre)
	{ this.genre = genre; }

	public int getPages()
	{ return pages; }

	public void setPages(int pages)
	{ this.pages = pages; }

	public int getStock()
	{ return stock; }

	public void setStock(int stock)
	{ this.stock = stock; }

	public BigDecimal getPrice()
	{ return price; }

	public void setPrice(BigDecimal price)
	{ this.price = price; }

	public void setParseid(String ids)
	{ this.id = ids; }

	public void setParseIsbn(String isbns)
	{ this.isbn = isbns; }

	public void setParsetitle(String titles)
	{ this.title = titles; }

	public void setParseauthor(String authors)
	{ this.author = authors; }

	public void setParsepages(String pages)
	{ this.pages = Integer.parseInt(pages); }

	public void setParsestock(String stocks)
	{ this.stock = Integer.parseInt(stocks); }

	public void setParseprice(String prices)
	{ this.price = new BigDecimal(prices.trim()); }

	public void setParsegenere(String genere)
	{
		this.genre = genereLibro.valueOf((genere.equalsIgnoreCase("comic") ? "FUMETTO"
				: genere.equalsIgnoreCase("programing") ? "PROGRAMMAZIONE" : "ALTRO"));
	}

	public boolean isValid()
	{
		if (isbn == null || isbn.isEmpty())
			return false;
		if (title == null || title.isEmpty())
			return false;
		if (author == null || author.isEmpty())
			return false;
		if (pages <= 0)
			return false;
		if (price == null || price.compareTo(BigDecimal.ZERO) <= 0)
			return false;
		return true;
	}

//		public void decreaseQuantity(int qty)
//		{
//			if(qty>0 && stock>=qty)
//				stock -= qty;
//			else if(qty>0 && stock<qty)
//				Console.print("Quantita richiesta non disponibile, rimangono solo "+ stock +" pezzi");
//				
//				
//		}

}
