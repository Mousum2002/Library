package view;

import java.io.File;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

import com.generation.bib.entities.Book;
import com.generation.bib.entities.ComicBook;
import com.generation.bib.entities.Programing;
import com.generation.bib.entities.genereLibro;
import com.generation.library.Console;

public class LibraryView
{

	public static void showMenu()
	{
		Scanner scanner;
		try
		{
			scanner = new Scanner(new File("src/template/menu.txt"));

			while (scanner.hasNextLine())
			{
				System.out.println(scanner.nextLine());
			}
			scanner.close();

		} catch (FileNotFoundException e)
		{
			System.out.println("Menu file non trovato");
		}
	}

	public static void showBook(Book book)
	{
		try
		{
			String template = Files.readString(Paths.get("src/template/bookInfo.txt"));
			String filled = template.replace("{TITLE}", book.getTitle()).replace("{AUTHOR}", book.getAuthor())
					.replace("{ISBN}", book.getIsbn()).replace("{GENRE}", book.getGenre().name())
					.replace("{PAGES}", String.valueOf(book.getPages()))
					.replace("{PRICE}", String.valueOf(book.getPrice()))
					.replace("{STOCK}", String.valueOf(book.getStock()));

			if (book instanceof ComicBook comic)
			{
				// inizialiazzato dentro l'if perche il book potrebbe essere 'OTHER' e in tal
				// caso non voglio creare una variabile inutile
				StringBuilder out = new StringBuilder(filled);

				out.append("\nIs color     		: ")
						.append(comic.GetColor() ? "Yes" : "No");
				out.append(System.lineSeparator()).append("\n========================================\n");
				System.out.println(out);
			} else if (book instanceof Programing prog)
			{
				StringBuilder out = new StringBuilder(filled);
				out.append(System.lineSeparator()).append("Is Java book 	: ")
						.append(prog.getIsjava() ? "Yes" : "No");
				System.out.println(out);
			} else
			{
				System.out.println(filled);
			}

		} catch (Exception e)
		{
			System.out.println("Cannot read book template: " + e.getMessage());
		}

	}

	public static Book askBookDetails()
	{
//		volevo mettere tutti gli if in altro classe di operazione ma diventava troppo complesso inutilemente
		Book b;
		Console.print("Inserire id");
		String id = Console.readString();
		Console.print("Inserire isbn");
		String isbn = Console.readString();
		Console.print("Inserire titolo");
		String title = Console.readString();
		Console.print("Inserire autore");
		String author = Console.readString();
		Console.print("Inserire numero pagine");
		int pages = Console.readInt();
		Console.print("Inserire prezzo");
		BigDecimal price = new BigDecimal(Console.readString());
		Console.print("Inserire quantita");
		int stock = Console.readInt();

		Console.print("Inserire genere tra FUMETTO, PROGRAMMAZIONE, ALTRO");

		String genreStr = Console.readString().toUpperCase();

		if (genreStr.equals("FUMETTO"))
		{
			Console.print("Inserire se a colori (true/false)");
			boolean iscolor = Console.readString().toLowerCase().equalsIgnoreCase("true");

//			b = new ComicBook();
//			ComicBook cb = (ComicBook) b;
			ComicBook cb = new ComicBook();
			cb.setColor(iscolor);
			b = cb;

		} else if (genreStr.equals("PROGRAMMAZIONE"))
		{
			Console.print("Il libro è in java? (true/false)");
			boolean isJava = Console.readString().toLowerCase().equals("true");
//			b = new Programing();
//			Programing p = (Programing) b;
			Programing p = new Programing();
			p.setIsjava(isJava);
			b = p;
		} else
		{
			b = new Book();
		}
		b.setId(id);
		b.setIsbn(isbn);
		b.setTitle(title);
		b.setAuthor(author);
		b.setPages(pages);
		b.setPrice(price);
		b.setStock(stock);
		b.setGenre(genereLibro.valueOf(genreStr));
		return b;
	}

	public static String askIsbn()
	{
		System.out.print("Enter ISBN "); 
		String isbn = Console.readString();
		return isbn;
		
	}

}
