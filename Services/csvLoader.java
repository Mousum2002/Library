package Services;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

import com.generation.bib.entities.Book;
import com.generation.bib.entities.ComicBook;
import com.generation.bib.entities.Programing;

import context.Context;

public class csvLoader implements Runnable

{

	static Connection conn = Context.getDependency(Connection.class);

//	assuma che i dati sono puliti specialmente il campo genere
	public static void setbookcsv(String f)
	{
		File file = new File(f);
		StringBuilder bookt = new StringBuilder("INSERT INTO books (id) VALUES "),
				sqlStatmentb = new StringBuilder(
						"INSERT INTO others (id, isbn, title, author, pages, stock, price) VALUES "),
				sqlStatmentc = new StringBuilder(
						"INSERT INTO comicbooks (id, isbn, title, author, is_color, pages, stock, price) VALUES "),
				sqlStatmentp = new StringBuilder(
						"INSERT INTO programingbooks (id, isbn, title, author, isjava, pages, stock, price) VALUES ");

		try (BufferedReader reader = new BufferedReader(new FileReader(file));)
		{
			long totalRows = Files.lines(Paths.get(file.getAbsolutePath())).count();
			String[] header = reader.readLine().split(";");
			String line;
			while ((line = reader.readLine()) != null)
			{
				Book b = linetoperson(line, header);
				if (totalRows == 2)
				{
					BookServices.addBook(Optional.of(b));
					return;
				}

				else if (b instanceof ComicBook comic)
				{
					// assumo che ci sarà sempre piu di 1 riga da inserire del tipo comic, errore
					// sql se non trim
					bookt.append(String.format("('%s'),", comic.getId()));
					sqlStatmentc.append(String.format("('%s','%s','%s','%s',%s,%s,%s,%s),", comic.getId(),
							comic.getIsbn(), comic.getTitle(), comic.getAuthor(), comic.GetColor(), comic.getPages(),
							comic.getStock(), comic.getPrice()));
				} else if (b instanceof Programing prog)
				{
					bookt.append(String.format("('%s'),", prog.getId()));
					sqlStatmentp.append(String.format("('%s','%s','%s','%s',%s,%s,%s,%s),", prog.getId(),
							prog.getIsbn(), prog.getTitle(), prog.getAuthor(), prog.getIsjava(), prog.getPages(),
							prog.getStock(), prog.getPrice()));

				} else
				{
					bookt.append(String.format("('%s'),", b.getId()));
					sqlStatmentb.append(String.format("('%s','%s','%s','%s',%s,%s,%s),", b.getId(), b.getIsbn(),
							b.getTitle(), b.getAuthor(), b.getPages(), b.getStock(), b.getPrice()));
				}
			}
		} catch (IOException e)
		{
			e.printStackTrace();
		}

		String book = bookt.toString(), b = sqlStatmentb.toString(), c = sqlStatmentc.toString(),
				p = sqlStatmentp.toString();
		book = book.endsWith(",") ? book.replaceAll(",$", " ON CONFLICT (id) DO NOTHING;") : null;
		b = b.endsWith(",") ? b.replaceAll(",$", " ON CONFLICT (id) DO NOTHING;") : null;
		c = c.endsWith(",") ? c.replaceAll(",$", " ON CONFLICT (id) DO NOTHING;") : null;
		p = p.endsWith(",") ? p.replaceAll(",$", " ON CONFLICT (id) DO NOTHING;") : null;

		sqlexcuter(book);
		sqlexcuter(b);
		sqlexcuter(c);
		sqlexcuter(p);

	}

	private static Book linetoperson(String line, String[] header)
	{

		String[] values = line.split(";");
		Book b = (values[9].equalsIgnoreCase("programing")) ? new Programing()
				: (values[9].equalsIgnoreCase("comic")) ? new ComicBook() : new Book();


		Method[] methods = b.getClass().getMethods();
		outer: for (int i = 0; i < header.length; i++)
		{
			String field = header[i];
			for (Method m : methods)
			{
				if (m.getName().equalsIgnoreCase("setParse" + field) && m.getParameterCount() == 1)
				{
					try
					{
						m.invoke(b, sanitize(values[i]));
						continue outer;
					} catch (IllegalAccessException e)
					{
						e.printStackTrace();
					} catch (InvocationTargetException e)
					{
						e.printStackTrace();
					}
				}

			}
		}
		return b;
	}
	
	private static <T> String sanitize(Object obj)
	{
		if (obj == null)
			return "";

		String value = String.valueOf(obj);

		// Then sanitize the String
		return value.replace("'", "''") // Escape SQL quotes
				.replace("\\", "\\\\") // Escape backslashes
				.replaceAll("[;\\x00]", ""); // Remove dangerous chars
	}

	private static void sqlexcuter(String cmd)
	{
		if (cmd == null)
		{
			return;
		}
		try (Statement stmt = conn.createStatement();)
		{
			stmt.executeUpdate(cmd);
		} catch (SQLException e)
		{
			e.printStackTrace();
		}

	}

	@Override
	public void run()
	{
		String f = "/Users/mousum/Documents/office work/JAVAESERCISSIO/csv_db_library/updatedb.csv";
		setbookcsv(f);
	}
	
	
	
//	if (values[9].equalsIgnoreCase("programing"))
//	{
//		b = new Programing();
//		else if (values[9].equalsIgnoreCase("comic"))
//		{
//			b = new ComicBook();
//
//			Method[] methods = b.getClass().getMethods();
//			for (int i = 0; i < header.length; i++)
//			{
//				String field = header[i];
//				for (Method m : methods)
//				{
//					if (m.getName().equalsIgnoreCase("setParse" + field) && m.getParameterCount() == 1)
//					{
//						try
//						{
//							m.invoke(b, values[i]);
//						} catch (IllegalAccessException e)
//						{
//							e.printStackTrace();
//						} catch (InvocationTargetException e)
//						{
//							e.printStackTrace();
//						}
//					}
//
//				}
//			}
//			return b;
//
//		} else if (values[9].equalsIgnoreCase("other"))
//		{
//			b = new Book();
//			Method[] methods = b.getClass().getMethods();
//
//			for (int i = 0; i < header.length; i++)
//			{
//				String valheader = header[i];
//
//				for (Method m : methods)
//				{
//					if (m.getName().equalsIgnoreCase("setParse" + valheader) && m.getParameterCount() == 1)
//					{
//						try
//						{
//							m.invoke(b, values[i]);
//						} catch (IllegalAccessException e)
//						{
//							// TODO Auto-generated catch block
//							e.printStackTrace();
//						} catch (InvocationTargetException e)
//						{
//							// TODO Auto-generated catch block
//							e.printStackTrace();
//						}
//					}
//
//				}
//			}

//			return b;
//		} else
//		{
//			System.out.println("formatto dati errato");
//			return null;
//		}



//	TODO: add csv reader from a local folder, that loops id field every time then controls the db if it contains add a bi dashboard for books sold connected to same server.
//	fare un singolo query per tutti i libri singolarmente potrebbe essere una sorta di overloading in server? 
//	problem to solve: come posso creare un insert dinamico che fa l'insert di tutti i libri in un colpo solo? pure per la ricerca per csv inserter

	// da vedere sql batching se rende piu efficente???
//	PreparedStatement ps = conn.prepareStatement("INSERT INTO books (title,price) VALUES (?,?)");
//	conn.setAutoCommit(false);  // Transaction
//
//	int count = 0;
//	for (String line : csvLines) {
//	    Book b = parseCsv(line);
//	    ps.setString(1, b.getTitle());
//	    ps.setBigDecimal(2, b.getPrice());
//	    ps.addBatch();
//	    
//	    if (++count % 1000 == 0) ps.executeBatch();  // Flush every 1000
//	}
//	ps.executeBatch();  // Final flush
//	conn.commit();      // All done!

//	public String toMultiInsert(List<Guest> guests)
//  {
//      String insert = "insert into Guest (firstname, lastname) values";
//      for(int i=0;i<guests.size();i++)
//      {
//          // utilizza attorno a tutte le variabili la tecnica di escaping
//          // quindi sanitizza le stringhe
//          // chiedi a Gemini...
//          Guest g = guests.get(i);
//          String guestString = "('"+ sanitize(g.getFirstName())+"','"+g.getLastName()+"')";
//          if(i<guests.size()-1)
//              guestString+=",";
//          insert+=guestString;
//      }
//      insert+=")";
//      return insert;
//  }

//	private String sanitize(String input) {
//      if (input == null) return null;
//      return input.replace("'", "''");  // Escape single quotes
//  }

//	@Override
//	public List<Guest> extractFrom(String filename) throws FileNotFoundException 
//	{
//		List<Guest> res = new ArrayList<Guest>();
//		// a questo livello se non trovo il file
//		// non me ne occupo io, se ne occupa chi mi chiama
//		FileReader reader = new FileReader(filename);
//		// fin tanto che ci sono righe
//		while(reader.hasNext())
//		{
//			// un metodo per leggere una riga
//			String line = reader.readString();
//			//Ismaele,Graziosi,2006-01-26,AAABBB01A01K222A,Lariano,Via dei campi 11
//
//			// un metodo per convertirla in un Guest
//			Guest newGuest = convertToGuest(line);
//			// un metodo per aggiungerlo alla lista
//			res.add(newGuest); // lo aggiungo alla mia lista
//		}
//		reader.close();
//		return res;
//	}

//		creare un hashmap(a) per il titolo colonna
//		utilizzare la lista dento per assegnare i valori per ogni colonna a hashmap(a)
//		fare il loop per creare un insert dinamico e prentivo di sql injection
//		l'oggetto deve essere creato dentro il loop
//		

//		HashMap<String, List> map = new HashMap<>();
//		List<String> id = new ArrayList<>(), Isbn = new ArrayList<>(), author = new ArrayList<>(),
//				pages = new ArrayList<>(), stock = new ArrayList<>(), price = new ArrayList<>(),
//				is_color = new ArrayList<>(), isjava = new ArrayList<>();
//
//		String filePath = "/Users/mousum/Documents/office work/JAVAESERCISSIO/csv_db_library/updatedb.csv";
//		File file = new File(filePath);
//
//		if (!file.exists())
//		{
//			System.out.println("Non trovato: " + filePath);
//			return;
//
//		} else if (!file.canRead())
//		{
//			System.out.println("File non legg: " + filePath);
//			return;
//		}
//
//		try (BufferedReader reader = new BufferedReader(new FileReader(file)))
//		{
//			int lineNumber = 0;
//			String line;
//
//			while ((line = reader.readLine()) != null)
//			{
//				lineNumber++;
//
//				if (lineNumber == 1)
//				{
//					String[] firstLine = line.split(";");
//					int lenLine = firstLine.length;
//					for (int i = 0; i < lenLine; i++)
//					{
//						map.put(firstLine[i], null);
//					}
//					continue;
//				}
//
////				id, Isbn,author,pages,stock,price,is_color,isjava
//
//				String[] lineN = line.split(";");
//				id.add(lineN[0]);
//				Isbn.add(lineN[1]);
//				author.add(lineN[2]);
//				pages.add(lineN[3]);
//				stock.add(lineN[4]);
//				price.add(lineN[5]);
//				is_color.add(lineN[6]);
//				isjava.add(lineN[7]);
//				
////				Java Reflection, Method,getMethod,e getMethods
////Voglio fare cosi o un funzione ricursivo
////				String[] columns = { "id", "Isbn", "author", "pages", "stock", "price", "is_color", "isjava" };
////				int rownum = 0;
////				do
////				{
////
////					for (String s : columns)
////					{
////						s.add(lineN[rownum]);
////						rownum++;
////					}
////				} while (rownum < columns.length);
//
//			}
//			map.put("id", id);
//			map.put("Isbn", Isbn);
//			map.put("author", author);
//			map.put("pages", pages);
//			map.put("stock", stock);
//			map.put("price", price);
//			map.put("is_color", is_color);
//			map.put("isjava", isjava);

}
