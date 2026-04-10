package Services;

import java.sql.*;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;

import com.generation.bib.entities.Book;
import com.generation.bib.entities.ComicBook;
import com.generation.bib.entities.Programing;
import com.generation.bib.entities.genereLibro;

import context.Context;
import view.LibraryView;


public class BookServices
{
	
	
	static Connection conn = Context.getDependency(Connection.class);
	
	

	
	
//	static LibraryView view = Context.getDependency(LibraryView.class); 
	
//	LA DIFFERENZA TRA questo e in maniera già fatto?
	 
	
//	LinkedList<Object> mixedList = new LinkedList<Object>();
//	Vector<Object> vector = new Vector<Object>();
//	perche è threadsafe? e la differenza?
	
//	come posso fare il import csv? e come posso collegare direttamente al db? perche creare un oggetto per tutti i libri sarebbe pesante? 
//	pure per fare il loop per tutti i libri per cercare se è presente in db....
	
	
	
	
	

	

	public static void addBook(Optional <Book> b)
	{
		
		Book book = b.orElseGet(LibraryView::askBookDetails);
		String bookidInsert = "INSERT INTO books (id) VALUES (?);";

		try (PreparedStatement stmt = conn.prepareStatement(bookidInsert);)
		{

			stmt.setString(1, book.getId());
			stmt.executeUpdate();

		} catch (SQLException e)
		{

			e.printStackTrace();
		}

		if (book instanceof ComicBook comic)
		{

			String ComicbookidInsert = "INSERT INTO comicbooks (id, isbn, title, author, is_color, pages, stock, price) VALUES (?,?, ?, ?, ?, ?, ?, ?);";
			try (PreparedStatement stmt = conn.prepareStatement(ComicbookidInsert))
			{

				stmt.setString(1, comic.getId());
				stmt.setString(2, comic.getIsbn());
				stmt.setString(3, comic.getTitle());
				stmt.setString(4, comic.getAuthor());
				stmt.setBoolean(5, comic.GetColor());
				stmt.setInt(6, comic.getPages());
				stmt.setInt(7, comic.getStock());
				stmt.setBigDecimal(8, comic.getPrice());
				stmt.executeUpdate();

			} catch (SQLException e)
			{

				e.printStackTrace();
			}

		} else if (book instanceof Programing prog)
		{
			String ProgrammingbookidInsert = "INSERT INTO programingbooks (id, isbn, title, author, isjava, pages, stock, price) VALUES (?,?, ?, ?, ?, ?, ?, ?);";

			try (PreparedStatement stmt = conn.prepareStatement(ProgrammingbookidInsert))
			{

				stmt.setString(1, prog.getId());
				stmt.setString(2, prog.getIsbn());
				stmt.setString(3, prog.getTitle());
				stmt.setString(4, prog.getAuthor());
				stmt.setBoolean(5, prog.getIsjava());
				stmt.setInt(6, prog.getPages());
				stmt.setInt(7, prog.getStock());
				stmt.setBigDecimal(8, prog.getPrice());
				stmt.executeUpdate();

			} catch (SQLException e)
			{

				e.printStackTrace();
			}

		} else
		{

			String OtherbookidInsert = "INSERT INTO others (id, isbn, title, author, pages, stock, price) VALUES (?,?, ?, ?, ?, ?, ?);";

			try (PreparedStatement stmt = conn.prepareStatement(OtherbookidInsert))
			{

				stmt.setString(1, book.getId());
				stmt.setString(2, book.getIsbn());
				stmt.setString(3, book.getTitle());
				stmt.setString(4, book.getAuthor());
				stmt.setInt(5, book.getPages());
				stmt.setInt(6, book.getStock());
				stmt.setBigDecimal(7, book.getPrice());
				stmt.executeUpdate();

			} catch (SQLException e)
			{

				e.printStackTrace();
			}

		}

	}

	// ho laciato il metodo con un input per futuri flessibilità in controller e
	// test
	public static void sellBook(String isbn)
	{

//		ho fatto il dlt solo da books perche altre tabelle con fk hanno dlt cascade
		String deletebyIsbn = "WITH to_delete AS (\n"
				+ "  SELECT b.id\n"
				+ "  FROM books b\n"
				+ "  LEFT JOIN comicbooks cb USING (id)\n"
				+ "  LEFT JOIN programingbooks pb USING (id)\n"
				+ "  LEFT JOIN others o USING (id)\n"
				+ "  WHERE COALESCE(cb.isbn, pb.isbn, o.isbn) = ?\n"
				+ "  ORDER BY b.id\n"
				+ "  LIMIT 1\n"
				+ ")\n"
				+ "DELETE FROM books\n"
				+ "USING to_delete\n"
				+ "WHERE books.id = to_delete.id;";

		try (PreparedStatement stmt = conn.prepareStatement(deletebyIsbn))
		{
			stmt.setString(1, isbn);

			int rowsDeleted = stmt.executeUpdate();
			if (rowsDeleted > 0)
			{
				System.out.println("Book sold with isbn: " + isbn);
			} else
			{
				System.out.println("No book found with isbn: " + isbn);
			}

		} catch (SQLException e)
		{
			e.printStackTrace();
		}

	}

	public static void infoBooks(String isbn)
	{

		String findByIsbn = "SELECT\n"
				+ "    COALESCE(c.isbn,  p.isbn,  o.isbn)   AS isbn,\n"
				+ "    COALESCE(c.title, p.title, o.title)  AS title,\n"
				+ "    COALESCE(c.author,p.author,o.author) AS author,\n"
				+ "    COALESCE(c.pages, p.pages, o.pages)  AS pages,\n"
				+ "    COALESCE(c.stock, p.stock, o.stock)  AS stock,\n"
				+ "    COALESCE(c.price, p.price, o.price)  AS price,\n"
				+ "    CASE\n"
				+ "        WHEN c.id IS NOT NULL THEN 'COMICBOOK'\n"
				+ "        WHEN p.id IS NOT NULL THEN 'PROGRAMMING'\n"
				+ "        WHEN o.id IS NOT NULL THEN 'OTHER'\n"
				+ "        ELSE 'not assigned'\n"
				+ "    END AS genere,\n"
				+ "    CASE\n"
				+ "        WHEN c.id IS NOT NULL THEN c.is_color\n"
				+ "        ELSE NULL\n"
				+ "    END AS is_color,\n"
				+ "    CASE\n"
				+ "        WHEN p.id IS NOT NULL THEN p.isjava\n"
				+ "        ELSE NULL\n"
				+ "    END AS has_java\n"
				+ "FROM books b\n"
				+ "LEFT JOIN comicbooks      c ON b.id = c.id\n"
				+ "LEFT JOIN programingbooks p ON b.id = p.id\n"
				+ "LEFT JOIN others          o ON b.id = o.id\n"
				+ "WHERE COALESCE(c.isbn, p.isbn, o.isbn) = ? \n"
				+ "LIMIT 1;";

		try (PreparedStatement stmt = conn.prepareStatement(findByIsbn))
		{
			stmt.setString(1, isbn);

			ResultSet rs = stmt.executeQuery();
			if (rs.next())
			{
				if (rs.getString("genere").equals("COMICBOOK"))
				{
					ComicBook comic = new ComicBook();
					comic.setIsbn(rs.getString("isbn"));
					comic.setTitle(rs.getString("title"));
					comic.setAuthor(rs.getString("author"));
					comic.setPages(rs.getInt("pages"));
					comic.setStock(rs.getInt("stock"));
					comic.setPrice(rs.getBigDecimal("price"));
					comic.setGenre(genereLibro.valueOf("FUMETTO"));
					comic.setColor(rs.getBoolean("is_color"));
					LibraryView.showBook(comic);
				} else if (rs.getString("genere").equals("PROGRAMMING"))
				{
					Programing prog = new Programing();
					prog.setIsbn(rs.getString("isbn"));
					prog.setTitle(rs.getString("title"));
					prog.setAuthor(rs.getString("author"));
					prog.setPages(rs.getInt("pages"));
					prog.setStock(rs.getInt("stock"));
					prog.setPrice(rs.getBigDecimal("price"));
					prog.setIsjava(rs.getBoolean("has_java"));
					prog.setGenre(genereLibro.valueOf("PROGRAMMAZIONE"));
					
					
					LibraryView.showBook(prog);
				} 
				else
				{
					Book book = new Book();
					book.setIsbn(rs.getString("isbn"));
					book.setTitle(rs.getString("title"));
					book.setAuthor(rs.getString("author"));
					book.setPages(rs.getInt("pages"));
					book.setStock(rs.getInt("stock"));
					book.setPrice(rs.getBigDecimal("price"));
					book.setGenre(genereLibro.valueOf( "ALTRO"));
					LibraryView.showBook(book);
				}
			} else
			{
				System.out.println("No book found with isbn: " + isbn);
			}

		} catch (SQLException e)
		{
			
			e.printStackTrace();
		}

	}

}
