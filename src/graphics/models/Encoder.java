package graphics.models;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import java.io.File;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.EOFException;
import java.io.IOException;

import java.nio.FloatBuffer;

import static org.lwjgl.opengl.GL30.*;

public class Encoder
{
	public static void encodeRsmc(Mesh mesh, String directory)
	{	
		float[] mvertices = new float[mesh.elements() * 8];
		
		glBindBuffer(GL_ARRAY_BUFFER, mesh.getVBO());
		glGetBufferSubData(GL_ARRAY_BUFFER, 0, mvertices);
		
		int[] mindices = new int[mvertices.length / 8];
		
		for(int i = 0; i < mindices.length; i += 1)
		{
			mindices[i] = i;
		}
		
		encodeRsmc(mvertices, mindices, directory);
	}
	
	public static void encodeRsmc(float[] mvertices, int[] mindices, String directory)
	{
		try
		{
			File objectFile = new File(directory);
			
			if(!objectFile.createNewFile())
			{
				objectFile.delete();
				objectFile.createNewFile();
			}
			
			DataOutputStream writer = new DataOutputStream(new FileOutputStream(objectFile));
			
			List<Vector3> vertices = new ArrayList<Vector3>();
			Map<Integer, Integer> duplicateVertices = new HashMap<Integer, Integer>(); // key = value in array, value = index in list vertices
			
			List<Vector3> normals = new ArrayList<Vector3>();
			Map<Integer, Integer> duplicateNormals = new HashMap<Integer, Integer>();
			
			List<Vector3> texCoords = new ArrayList<Vector3>();
			Map<Integer, Integer> duplicateTexCoords = new HashMap<Integer, Integer>();
			
			for(int i = 0; i < mvertices.length; i += 8)
			{
				Vector3 vertex = new Vector3(mvertices[i], mvertices[i + 1], mvertices[i + 2]);
				
				if(!vertices.contains(vertex))
				{
					vertices.add(vertex);
				}
				
				duplicateVertices.put(i / 8, vertices.indexOf(vertex));
				
				Vector3 normal = new Vector3(mvertices[i + 3], mvertices[i + 4], mvertices[i + 5]);
				
				if(!normals.contains(normal))
				{
					normals.add(normal);
				}
				
				duplicateNormals.put(i / 8, normals.indexOf(normal));
				
				Vector3 texCoord = new Vector3(mvertices[i + 6], mvertices[i + 7], 0.0f);
				
				if(!texCoords.contains(texCoord))
				{
					texCoords.add(texCoord);
				}
				
				duplicateTexCoords.put(i / 8, texCoords.indexOf(texCoord));
			}
			
			List<Integer> vertexIndices = new ArrayList<Integer>();
			List<Integer> normalIndices = new ArrayList<Integer>();
			List<Integer> texCoordIndices = new ArrayList<Integer>();
			
			for(int i = 0; i < mindices.length; i += 1)
			{
				vertexIndices.add(duplicateVertices.get(mindices[i]));
				normalIndices.add(duplicateNormals.get(mindices[i]));
				texCoordIndices.add(duplicateTexCoords.get(mindices[i]));
			}
			
			writer.writeInt(vertices.size());
			writer.writeInt(normals.size());
			writer.writeInt(texCoords.size());
			writer.writeInt(vertexIndices.size());
			
			for(int i = 0; i < vertices.size(); i += 1)
			{
				Vector3 vertex = vertices.get(i);
				
				writer.writeFloat(vertex.x);
				writer.writeFloat(vertex.y);
				writer.writeFloat(vertex.z);
			}
			
			for(int i = 0; i < normals.size(); i += 1)
			{
				Vector3 vertex = normals.get(i);
				
				writer.writeFloat(vertex.x);
				writer.writeFloat(vertex.y);
				writer.writeFloat(vertex.z);
			}
			
			for(int i = 0; i < texCoords.size(); i += 1)
			{
				Vector3 vertex = texCoords.get(i);
				
				writer.writeFloat(vertex.x);
				writer.writeFloat(vertex.y);
			}
			
			for(int i = 0; i < vertexIndices.size(); i += 1)
			{
				if(vertices.size() > Short.MAX_VALUE)
					writer.writeInt(vertexIndices.get(i));
				else if(vertices.size() > Byte.MAX_VALUE)
					writer.writeShort((short) (int) vertexIndices.get(i));
				else
					writer.writeByte((byte) (int) vertexIndices.get(i));
				
				if(normals.size() > Short.MAX_VALUE)
					writer.writeInt(normalIndices.get(i));
				else if(normals.size() > Byte.MAX_VALUE)
					writer.writeShort((short) (int) normalIndices.get(i));
				else
					writer.writeByte((byte) (int) normalIndices.get(i));
				
				if(texCoords.size() > Short.MAX_VALUE)
					writer.writeInt(texCoordIndices.get(i));
				else if(texCoords.size() > Byte.MAX_VALUE)
					writer.writeShort((short) (int) texCoordIndices.get(i));
				else
					writer.writeByte((byte) (int) texCoordIndices.get(i));
			}
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
	}
	
	public static void encodeRsr(Model3D model, String functionalSubdirectory, String directory)
	{
		File modelFile = new File(directory);
		
		try
		{
			if(!modelFile.createNewFile())
			{
				modelFile.delete();
				modelFile.createNewFile();
			}
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
		
		try(BufferedWriter writer = new BufferedWriter(new FileWriter(modelFile, true)))
		{	
			Map<String, Node> nodes = model.getNodes();
			List<String> keySet = new ArrayList<String>(nodes.keySet());
			List<Node> nodesList = new ArrayList<Node>(nodes.values());
			List<Node> sortedNodes = new ArrayList<Node>(nodesList.size());
			int numLayers = 0;
			
			for(int i = 0; i < nodesList.size(); i += 1)
			{
				Node node = nodesList.get(i);
				
				int layer = 0;
				
				while(true)
				{
					if(node.getParent() != null)
					{
						layer += 1;
						node = node.getParent();
					}
					else break;
				}
				
				numLayers = Math.max(layer, numLayers);
			}
			
			List<Node> prevLayer = new ArrayList<Node>();
			
			for(int i = 0; i <= numLayers; i += 1)
			{
				List<Node> currentLayer = new ArrayList<Node>();
				
				if(i == 0)
				{
					for(int ii = 0; ii < nodesList.size(); ii += 1)
					{
						if(nodesList.get(ii).getParent() == null) currentLayer.add(nodesList.get(ii));
					}
				}
				else
				{
					for(int ii = 0; ii < nodesList.size(); ii += 1)
					{
						if(prevLayer.contains(nodesList.get(ii).getParent()))
						{	
							currentLayer.add(nodesList.get(ii));
						}
					}
				}
				
				prevLayer = new ArrayList<Node>();
				
				for(int ii = 0; ii < currentLayer.size(); ii += 1)
				{
					sortedNodes.add(currentLayer.get(ii));
					prevLayer.add(currentLayer.get(ii));
				}
			}
			
			for(int i = 0; i < sortedNodes.size(); i += 1)
			{	
				Node node = sortedNodes.get(i);
				
				String parentName = "null";
				
				for(int ii = 0; ii < keySet.size(); ii += 1)
				{
					if(nodes.get(keySet.get(ii)) == node.getParent())
					{
						parentName = keySet.get(ii);
						
						break;
					}
				}
				
				String name = "null";
				
				for(int ii = 0; ii < keySet.size(); ii += 1)
				{
					if(nodes.get(keySet.get(ii)) == node)
					{
						name = keySet.get(ii);
						
						break;
					}
				}
				
				writer.write(name + " " + parentName + " " + functionalSubdirectory + "_" + name + " " + functionalSubdirectory + "_" + name + "\n");
			}
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
	}
	
	public static class Vector3
	{
		public float x, y, z;
		
		public Vector3(float x, float y, float z)
		{
			this.x = x;
			this.y = y;
			this.z = z;
		}
		
		@Override
		public boolean equals(Object o)
		{
			if(o == null || !(o instanceof Vector3))
				return false;
			
			Vector3 v = (Vector3) o;
			
			return x == v.x && y == v.y && z == v.z;
		}
	}
}