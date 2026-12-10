package graphics.models;

import java.util.Scanner;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

import java.io.File;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.EOFException;
import java.io.IOException;

import java.awt.image.BufferedImage;

import graphics.*;

public class Decoder
{
	Scene scene;
	
	public Decoder(Scene scene)
	{
		this.scene = scene;
		
		scene.addTexture(ImageTools.loadTexture("./data/textures/diffuse/placeholder.png"), "diffuse_placeholder");
		scene.addTexture(ImageTools.loadTexture("./data/textures/diffuse/placeholder.png"), "specular_placeholder");//ImageTools.loadTexture(Shapes.createRect(1, 1, new java.awt.Color(0, 0, 0), null, 0)), "specular_placeholder");
		scene.addTexture(ImageTools.loadTexture("./data/textures/emission/placeholder.png"), "emission_placeholder");
	}
	
	public Mesh importMesh(String directory)
	{
		if(directory.endsWith(".obj"))
		{
			try
			{
				return decodeObj(directory);
			}
			catch(IOException e)
			{
				e.printStackTrace();
				
				return null;
			}
		}
		else if(directory.endsWith(".rsmc"))
		{
			return decodeRsmc(directory);
		}
		
		return null;
	}
	
	public Mesh decodeObj(String directory) throws IOException
	{
		long startTime = System.currentTimeMillis();
		
		File modelFile = new File(directory);
		Scanner fileScanner = new Scanner(modelFile);
		
		List<Float> vertices = new ArrayList<Float>();
		List<Integer> vertexIndices = new ArrayList<Integer>();
		List<Float> normals = new ArrayList<Float>();
		List<Integer> normalIndices = new ArrayList<Integer>();
		List<Float> texCoords = new ArrayList<Float>();
		List<Integer> texCoordIndices = new ArrayList<Integer>();
		List<Integer> faceVertices = new ArrayList<Integer>();
		List<Integer> faceNormals = new ArrayList<Integer>();
		List<Integer> faceTexCoords = new ArrayList<Integer>();
		
		while(fileScanner.hasNextLine())
		{
			String line = fileScanner.nextLine();
			Scanner lineScanner = new Scanner(line);
			
			if(!lineScanner.hasNext())
				continue;
			
			String token1 = lineScanner.next();
			
			if(token1.equals("v")) // vertex definition
			{
				while(!lineScanner.hasNextFloat())
				{
					lineScanner.next();
				}
				
				float x = lineScanner.nextFloat();
				
				while(!lineScanner.hasNextFloat())
				{
					lineScanner.next();
				}
				
				float y = lineScanner.nextFloat();
				
				while(!lineScanner.hasNextFloat())
				{
					lineScanner.next();
				}
				
				float z = lineScanner.nextFloat();
				
				vertices.add(x);
				vertices.add(y);
				vertices.add(z);
			}
			else if(token1.equals("vn")) // vertex normal definition
			{
				while(!lineScanner.hasNextFloat())
				{
					lineScanner.next();
				}
				
				float x = lineScanner.nextFloat();
				
				while(!lineScanner.hasNextFloat())
				{
					lineScanner.next();
				}
				
				float y = lineScanner.nextFloat();
				
				while(!lineScanner.hasNextFloat())
				{
					lineScanner.next();
				}
				
				float z = lineScanner.nextFloat();
				
				normals.add(x);
				normals.add(y);
				normals.add(z);
			}
			else if(token1.equals("vt")) // texture coordinate definition
			{
				while(!lineScanner.hasNextFloat())
				{
					lineScanner.next();
				}
				
				float u = lineScanner.nextFloat();
				
				while(!lineScanner.hasNextFloat())
				{
					lineScanner.next();
				}
				
				float v = lineScanner.nextFloat();
				
				texCoords.add(u);
				texCoords.add(v);
			}
			else if(token1.equals("f"))
			{
				String[] vertex1 = lineScanner.next().split("/");
				
				int v = Integer.decode(vertex1[0]) - 1;
				int vn = Integer.decode(vertex1[2]) - 1;
				int vt = Integer.decode(vertex1[1]) - 1;
				
				vertexIndices.add(v);
				normalIndices.add(vn);
				texCoordIndices.add(vt);
				
				String[] vertex2 = lineScanner.next().split("/");
				
				v = Integer.decode(vertex2[0]) - 1;
				vn = Integer.decode(vertex2[2]) - 1;
				vt = Integer.decode(vertex2[1]) - 1;
				
				vertexIndices.add(v);
				normalIndices.add(vn);
				texCoordIndices.add(vt);
				
				String[] vertex3 = lineScanner.next().split("/");
				
				v = Integer.decode(vertex3[0]) - 1;
				vn = Integer.decode(vertex3[2]) - 1;
				vt = Integer.decode(vertex3[1]) - 1;
				
				vertexIndices.add(v);
				normalIndices.add(vn);
				texCoordIndices.add(vt);
			}
		}
		
		List<Float> vertexArrList = new ArrayList<Float>();
		List<Integer> faceArrList = new ArrayList<Integer>();
		List<VertexData> vertexData = new ArrayList<VertexData>();
		
		for(int i = 0; i < vertexIndices.size(); i += 1)
		{
			VertexData vData = new VertexData(vertexIndices.get(i), normalIndices.get(i), texCoordIndices.get(i));
			
			vertexArrList.add(vertices.get(vData.v * 3));
			vertexArrList.add(vertices.get(vData.v * 3 + 1));
			vertexArrList.add(vertices.get(vData.v * 3 + 2));
			
			vertexArrList.add(normals.get(vData.vn * 3));
			vertexArrList.add(normals.get(vData.vn * 3 + 1));
			vertexArrList.add(normals.get(vData.vn * 3 + 2));
			
			vertexArrList.add(texCoords.get(vData.vt * 2));
			vertexArrList.add(texCoords.get(vData.vt * 2 + 1));
			
			faceArrList.add(faceArrList.size());
		}
		
		float[] vertexArr = new float[vertexArrList.size()];
		
		for(int i = 0; i < vertexArr.length; i += 1)
		{
			vertexArr[i] = vertexArrList.get(i);
		}
		
		int[] faceArr = new int[faceArrList.size()];
		
		for(int i = 0; i < faceArr.length; i += 1)
		{
			faceArr[i] = faceArrList.get(i);
		}
		
		Mesh mesh = new Mesh(vertexArr, faceArr);
		
		long endTime = System.currentTimeMillis();
		
		return mesh;
	}
	
	public Mesh decodeRsmc(String directory)
	{
		try
		{
			File modelFile = new File(directory);
			DataInputStream reader = new DataInputStream(new FileInputStream(modelFile));
			
			float[] vertices = new float[reader.readInt() * 3];
			float[] normals = new float[reader.readInt() * 3];
			float[] texCoords = new float[reader.readInt() * 2];
			int[] indexes = new int[reader.readInt() * 3];
			
			for(int i = 0; i < vertices.length; i += 1)
			{
				vertices[i] = reader.readFloat();
			}
			
			for(int i = 0; i < normals.length; i += 1)
			{
				normals[i] = reader.readFloat();
			}
			
			for(int i = 0; i < texCoords.length; i += 1)
			{
				texCoords[i] = reader.readFloat();
			}
			
			for(int i = 0; i < indexes.length; i += 3)
			{
				if(vertices.length / 3 > Short.MAX_VALUE)
					indexes[i] = reader.readInt();
				else if(vertices.length / 3 > Byte.MAX_VALUE)
					indexes[i] = reader.readShort();
				else
					indexes[i] = reader.readByte();
				
				if(normals.length / 3 > Short.MAX_VALUE)
					indexes[i + 1] = reader.readInt();
				else if(normals.length / 3 > Byte.MAX_VALUE)
					indexes[i + 1] = reader.readShort();
				else
					indexes[i + 1] = reader.readByte();
				
				if(texCoords.length / 2 > Short.MAX_VALUE)
					indexes[i + 2] = reader.readInt();
				else if(texCoords.length / 2 > Byte.MAX_VALUE)
					indexes[i + 2] = reader.readShort();
				else
					indexes[i + 2] = reader.readByte();
			}
			
			float[] finalVertices = new float[indexes.length / 3 * 8];
			int[] finalIndices = new int[indexes.length / 3];
			
			int v = 0, vn = 0, vt = 0;
			
			for(int i = 0; i < indexes.length / 3; i += 1)
			{
				v = indexes[i * 3];
				vn = indexes[i * 3 + 1];
				vt = indexes[i * 3 + 2];
				
				finalVertices[i * 8] = vertices[v * 3];
				finalVertices[i * 8 + 1] = vertices[v * 3 + 1];
				finalVertices[i * 8 + 2] = vertices[v * 3 + 2];
				
				finalVertices[i * 8 + 3] = normals[vn * 3];
				finalVertices[i * 8 + 4] = normals[vn * 3 + 1];
				finalVertices[i * 8 + 5] = normals[vn * 3 + 2];
				
				finalVertices[i * 8 + 6] = texCoords[vt * 2];
				finalVertices[i * 8 + 7] = texCoords[vt * 2 + 1];
				
				finalIndices[i] = i;
			}
			
			return new Mesh(finalVertices, finalIndices);
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
		
		return null;
	}
	
	public Model3D importModel(String directory)
	{
		if(directory.endsWith(".rsr"))
		{
			return decodeRsr("./data/models/" + directory);
		}
		
		return null;
	}
	
	public Model3D decodeRsr(String directory)
	{
		try
		{
			File modelFile = new File(directory);
			Scanner fileScanner = new Scanner(modelFile);
			Map<String, Node> nodes = new HashMap<String, Node>();
			String parentNode = null;
			
			while(fileScanner.hasNextLine())
			{
				String line = fileScanner.nextLine();
				Scanner lineScanner = new Scanner(line);
				
				String name = lineScanner.next();
				String parentName = lineScanner.next();
				String meshString = lineScanner.next();
				String materialString = lineScanner.next();
				
				if (parentNode == null) parentNode = name;
				Node node = new Node(scene.importMesh(meshString), importMaterial("./data/textures/materials/" + materialString.replace('_', '/') + ".rst"), nodes.get(parentName));
				nodes.put(name, node);
			}
			
			return new Model3D(nodes, parentNode);
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
		
		return null;
	}
	
	public Material importMaterial(String directory)
	{
		try
		{
			if(directory.endsWith(".rst"))
			{
				return decodeRst(directory);
			}
		}
		catch(Throwable t)
		{
			t.printStackTrace();
		}
		
		return new Material(scene.getTexture("diffuse_placeholder"), scene.getTexture("specular_placeholder"), scene.getTexture("emission_placeholder"), 1);
	}
	
	public Material decodeRst(String directory)
	{
		try
		{
			File materialFile = new File(directory);
			Scanner fileScanner = new Scanner(materialFile);
			
			int diffuseIndex = -1;
			int specularIndex = -1;
			int emissionIndex = -1;
			int shininess = 1;
			
			while(fileScanner.hasNextLine())
			{
				String line = fileScanner.nextLine();
				Scanner lineScanner = new Scanner(line);
				
				if(!lineScanner.hasNext())
					continue;
				
				String token = lineScanner.next();
				
				if(token.equals("diffuse"))
				{
					String name = lineScanner.next();
					
					if(scene.getTexture("diffuse_" + name) != -1)
					{
						diffuseIndex = scene.getTexture("diffuse_" + name);
						
						if(lineScanner.hasNextInt())
						{
							int num = lineScanner.nextInt();
							
							for(int i = 0; i < num; i += 1)
								fileScanner.nextLine();
						}
						
						continue;
					}
					
					if(!lineScanner.hasNextInt())
					{
						String[] nameArr = name.split("_");
						String diffuseDir = "./data/textures/diffuse";
						
						for(int i = 0; i < nameArr.length; i += 1)
							diffuseDir = diffuseDir + "/" + nameArr[i];
						
						BufferedImage diffuse = Shapes.loadImage(diffuseDir + ".png");
						
						if(lineScanner.hasNextInt())
							diffuse = Shapes.setAlpha(diffuse, lineScanner.nextInt());
						
						diffuseIndex = ImageTools.loadTexture(diffuse);
						scene.addTexture(diffuseIndex, "diffuse_" + name);
					}
					else
					{
						BufferedImage[] diffuse = new BufferedImage[lineScanner.nextInt()];
						int[] diffuseX = new int[diffuse.length];
						int[] diffuseY = new int[diffuse.length];
						
						for(int i = 0; i < diffuse.length; i += 1)
						{
							line = fileScanner.nextLine();
							lineScanner = new Scanner(line);
							
							if(lineScanner.hasNextInt())
							{
								int r = lineScanner.nextInt();
								int g = lineScanner.nextInt();
								int b = lineScanner.nextInt();
								int a = lineScanner.nextInt();
								int x = lineScanner.nextInt();
								int y = lineScanner.nextInt();
								int w = lineScanner.nextInt();
								int h = lineScanner.nextInt();
								
								diffuse[i] = Shapes.createRect(w, h, new java.awt.Color(r, g, b, a), null, 0);
								diffuseX[i] = x;
								diffuseY[i] = y;
							}
							else
							{
								String[] diffuseNameArr = lineScanner.next().split("_");
								String diffuseDir = "./data/textures/diffuse/";
								
								for(int ii = 0; ii < diffuseNameArr.length; ii += 1)
									diffuseDir = diffuseDir + "/" + diffuseNameArr[ii];
								
								int a = lineScanner.nextInt();
								int x = lineScanner.nextInt();
								int y = lineScanner.nextInt();
								
								if(lineScanner.hasNextInt())
								{
									int w = lineScanner.nextInt();
									int h = lineScanner.nextInt();
									
									diffuse[i] = Shapes.resizeImage(Shapes.setAlpha(Shapes.loadImage(diffuseDir + ".png"), a), w, h);
									diffuseX[i] = x;
									diffuseY[i] = y;
									
									continue;
								}
								
								diffuse[i] = Shapes.setAlpha(Shapes.loadImage(diffuseDir + ".png"), a);
								diffuseX[i] = x;
								diffuseY[i] = y;
							}
						}
						
						diffuseIndex = ImageTools.loadTexture(Shapes.combineImages(diffuse, diffuseX, diffuseY));
						scene.addTexture(diffuseIndex, "diffuse_" + name);
					}
				}
				else if(token.equals("specular"))
				{
					String name = lineScanner.next();
					
					if(scene.getTexture("specular_" + name) != -1)
					{
						specularIndex = scene.getTexture("specular_" + name);
						
						if(lineScanner.hasNextInt())
						{
							int num = lineScanner.nextInt();
							
							for(int i = 0; i < num; i += 1)
								fileScanner.nextLine();
						}
						
						continue;
					}
					
					if(!lineScanner.hasNextInt())
					{
						String[] nameArr = name.split("_");
						String specularDir = "./data/textures/specular/";
						
						for(int i = 0; i < nameArr.length; i += 1)
							specularDir = specularDir + "/" + nameArr[i];
						
						BufferedImage specular = Shapes.loadImage(specularDir + ".png");
						
						if(lineScanner.hasNextInt())
							specular = Shapes.setAlpha(specular, lineScanner.nextInt());
						
						specularIndex = ImageTools.loadTexture(specular);
						scene.addTexture(specularIndex, "specular_" + name);
					}
					else
					{
						BufferedImage[] specular = new BufferedImage[lineScanner.nextInt()];
						int[] specularX = new int[specular.length];
						int[] specularY = new int[specular.length];
						
						for(int i = 0; i < specular.length; i += 1)
						{
							line = fileScanner.nextLine();
							lineScanner = new Scanner(line);
							
							if(lineScanner.hasNextInt())
							{
								int r = lineScanner.nextInt();
								int g = lineScanner.nextInt();
								int b = lineScanner.nextInt();
								int a = lineScanner.nextInt();
								int x = lineScanner.nextInt();
								int y = lineScanner.nextInt();
								int w = lineScanner.nextInt();
								int h = lineScanner.nextInt();
								
								specular[i] = Shapes.createRect(w, h, new java.awt.Color(r, g, b, a), null, 0);
								specularX[i] = x;
								specularY[i] = y;
							}
							else
							{
								String[] specularNameArr = lineScanner.next().split("_");
								String specularDir = "./data/textures/specular/";
								
								for(int ii = 0; ii < specularNameArr.length; ii += 1)
									specularDir = specularDir + "/" + specularNameArr[ii];
								
								int a = lineScanner.nextInt();
								int x = lineScanner.nextInt();
								int y = lineScanner.nextInt();
								
								specular[i] = Shapes.setAlpha(Shapes.loadImage(specularDir + ".png"), a);
								specularX[i] = x;
								specularY[i] = y;
							}
						}
						
						specularIndex = ImageTools.loadTexture(Shapes.combineImages(specular, specularX, specularY));
						scene.addTexture(specularIndex, "specular_" + name);
					}
				}
				else if(token.equals("emission"))
				{
					String name = lineScanner.next();
					
					if(scene.getTexture("emission_" + name) != -1)
					{
						emissionIndex = scene.getTexture("emission_" + name);
						
						if(lineScanner.hasNextInt())
						{
							int num = lineScanner.nextInt();
							
							for(int i = 0; i < num; i += 1)
								fileScanner.nextLine();
						}
						
						continue;
					}
					
					if(!lineScanner.hasNextInt())
					{
						String[] nameArr = name.split("_");
						String emissionDir = "./data/textures/emission/";
						
						for(int ii = 0; ii < nameArr.length; ii += 1)
							emissionDir = emissionDir + "/" + nameArr[ii];
						
						BufferedImage emission = Shapes.loadImage(emissionDir + ".png");
						
						if(lineScanner.hasNextInt())
							emission = Shapes.setAlpha(emission, lineScanner.nextInt());
						
						emissionIndex = ImageTools.loadTexture(emission);
						scene.addTexture(emissionIndex, "emission_" + name);
					}
					else
					{
						BufferedImage[] emission = new BufferedImage[lineScanner.nextInt()];
						int[] emissionX = new int[emission.length];
						int[] emissionY = new int[emission.length];
						
						for(int i = 0; i < emission.length; i += 1)
						{
							line = fileScanner.nextLine();
							lineScanner = new Scanner(line);
							
							if(lineScanner.hasNextInt())
							{
								int r = lineScanner.nextInt();
								int g = lineScanner.nextInt();
								int b = lineScanner.nextInt();
								int a = lineScanner.nextInt();
								int x = lineScanner.nextInt();
								int y = lineScanner.nextInt();
								int w = lineScanner.nextInt();
								int h = lineScanner.nextInt();
								
								emission[i] = Shapes.createRect(w, h, new java.awt.Color(r, g, b, a), null, 0);
								emissionX[i] = x;
								emissionY[i] = y;
							}
							else
							{
								String[] emissionNameArr = lineScanner.next().split("_");
								String emissionDir = "./data/textures/emission/";
								
								for(int ii = 0; ii < emissionNameArr.length; ii += 1)
									emissionDir = emissionDir + "/" + emissionNameArr[ii];
								
								int a = lineScanner.nextInt();
								int x = lineScanner.nextInt();
								int y = lineScanner.nextInt();
								
								emission[i] = Shapes.setAlpha(Shapes.loadImage(emissionDir + ".png"), a);
								emissionX[i] = x;
								emissionY[i] = y;
							}
						}
						
						emissionIndex = ImageTools.loadTexture(Shapes.combineImages(emission, emissionX, emissionY));
						scene.addTexture(emissionIndex, "emission_" + name);
					}
				}
				else if(token.equals("shininess"))
				{
					shininess = lineScanner.nextInt();
				}
			}
			
			if(diffuseIndex == -1)
				diffuseIndex = scene.getTexture("diffuse_placeholder");
			if(specularIndex == -1)
				specularIndex = scene.getTexture("specular_placeholder");
			if(emissionIndex == -1)
				return new Material(diffuseIndex, specularIndex, shininess);
			
			return new Material(diffuseIndex, specularIndex, emissionIndex, shininess);
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
		
		return new Material(scene.getTexture("diffuse_placeholder"), scene.getTexture("specular_placeholder"), scene.getTexture("emission_placeholder"), 1);
	}
	
	private class VertexData
	{
		int v;
		int vn;
		int vt;
		
		public VertexData(int v, int vn, int vt)
		{
			this.v = v;
			this.vn = vn;
			this.vt = vt;
		}
		
		@Override
		public boolean equals(Object o)
		{
			if(o == null || !(o instanceof VertexData))
				return false;
			
			VertexData vd = (VertexData) o;
			
			return v == vd.v && vn == vd.vn && vt == vd.vt;
		}
	}
}