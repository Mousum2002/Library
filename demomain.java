import java.lang.reflect.Method;

import com.generation.bib.entities.Book;
import com.generation.bib.entities.Programing;
import com.generation.library.Console;

public class demomain
{

//	public static void main(String[] args)
//	{
//		
//		Book b = new Programing();
//		Method[] methods = b.getClass().getMethods();
//		for (Method m :methods) {
//			Console.print(m.getName());
//		}
		
//		HashMap<String, List> map = new HashMap<>();
//		List<String> id = new ArrayList<>(), Isbn = new ArrayList<>(), author = new ArrayList<>(),title = new ArrayList<>(),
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
//		try
//		{
//			BufferedReader reader = new BufferedReader(new FileReader(file));
//			String line;
//			int lineNumber = 0;
//			while ((line = reader.readLine()) != null)
//			{
//				
//				lineNumber ++;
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
//				String[] lineN = line.split(";");
//				id.add(lineN[0]);
//				Isbn.add(lineN[1]);
//				title.add(lineN[2]);
//				author.add(lineN[3]);
//				pages.add(lineN[4]);
//				stock.add(lineN[5]);
//				price.add(lineN[6]);
//				is_color.add(lineN[7]);
//				isjava.add(lineN[8]);
//
//			}
//			
//			map.put("id", id);
//			map.put("title", title);
//			map.put("Isbn", Isbn);
//			map.put("author", author);
//			map.put("pages", pages);
//			map.put("stock", stock);
//			map.put("price", price);
//			map.put("is_color", is_color);
//			map.put("isjava", isjava);
//			
//
//		} catch (FileNotFoundException e)
//		{
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		} catch (IOException e)
//		{
//			// TODO Auto-generated catch block
//			e.printStackTrace();
//		}

	

}
