package graphics;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import org.joml.*;

import graphics.models.*;

import graphics.lights.*;

import graphics.gui.*;

import java.lang.Math;

import static org.lwjgl.opengl.GL40.*;

public class Scene
{
	Map<String, Mesh> meshes;
	Map<String, Integer> textures;
	
	public Camera camera;
	
	List<Model3D> models;
	Map<Integer, List<RSLabel>> layers;
	
	LightHandler lights;
	public Decoder decoder;
	
	public Scene()
	{
		meshes = new HashMap<String, Mesh>();
		textures = new HashMap<String, Integer>();
		layers = new HashMap<Integer, List<RSLabel>>();
		
		camera = new Camera(new Vector3f(0.0f, 1.6f, -3.0f));
		models = new ArrayList<Model3D>();
	}
	
	public void clear()
	{
		clearMeshes();
		clearTextures();
		clearLabels();
		clearModels();
		lights.clearPointLights();
	}
	
	public void clearMeshes()
	{
		meshes.forEach((String t, Mesh u) ->
		{
			glDeleteVertexArrays(u.getVAO());
			glDeleteBuffers(u.getVBO());
		});
		
		meshes = new HashMap<String, Mesh>();
	}
	
	public void clearTextures()
	{
		textures.forEach((String t, Integer u) ->
		{
			glDeleteTextures(u);
		});
		
		textures = new HashMap<String, Integer>();
	}
	
	public void clearLabels()
	{
		layers = new HashMap<Integer, List<RSLabel>>();
	}
	
	public void clearModels()
	{
		models = new ArrayList<Model3D>();
	}
	
	public void setDecoder(Decoder decoder)
	{
		this.decoder = decoder;
	}
	
	public void addLabel(RSLabel label, int layer)
	{
		if(layers.get(Integer.valueOf(layer)) == null)
		{
			layers.put(layer, new ArrayList<RSLabel>());
		}
		
		layers.get(layer).add(label);
	}
	
	public boolean removeLabel(RSLabel label, int layer)
	{
		return layers.get(layer).remove(label);
	}
	
	public Mesh getMesh(String key)
	{
		return meshes.get(key);
	}
	
	public boolean addMesh(Mesh mesh, String name)
	{
		if(!meshes.containsKey(name))
		{
			meshes.put(name, mesh);
			
			return true;
		}
		
		return false;
	}
	
	public boolean removeMesh(String key)
	{
		if(meshes.containsKey(key))
		{	
			Mesh mesh = meshes.remove(key);
			
			glDeleteVertexArrays(mesh.getVAO());
			glDeleteBuffers(mesh.getVBO());
			
			return true;
		}
		
		return false;
	}
	
	public int getTexture(String key)
	{
		try
		{
			return textures.get(key);
		}
		catch(NullPointerException e)
		{
			return -1;
		}
	}
	
	public boolean addTexture(int texture, String name)
	{
		if(!textures.containsKey(name))
		{
			textures.put(name, texture);
			
			return true;
		}
		
		return false;
	}
	
	public boolean removeTexture(String key)
	{
		if(textures.containsKey(key))
		{
			int texture = textures.remove(key);
			
			glDeleteTextures(texture);
			
			return true;
		}
		
		return false;
	}
	
	public boolean addModel(Model3D model)
	{
		if(!models.contains(model))
		{
			models.add(model);
			
			return true;
		}
		
		return false;
	}
	
	public boolean removeModel(Model3D model)
	{
		return models.remove(model);
	}
	
	public Mesh importMesh(String name)
	{
		if (meshes.get(name) != null) return getMesh(name);
		
		String directory = "./data/models/" + name.replace('_', '/');
		
		Mesh mesh = decoder.importMesh(directory + ".rsmc");
		addMesh(mesh, name);
		
		return mesh;
	}
	
	public int addPointLight(PointLight light)
	{
		return lights.addPointLight(light);
	}
	
	public boolean removePointLight(PointLight light)
	{
		return lights.removePointLight(light);
	}
	
	public boolean removePointLight(int lightIndex)
	{
		return lights.removePointLight(lightIndex);
	}
	
	public void updatePointLight(PointLight light)
	{
		lights.updatePointLight(light);
	}
	
	public void updatePointLight(int lightIndex)
	{
		lights.updatePointLight(lightIndex);
	}
	
	public void clearPointLights()
	{
		lights.clearPointLights();
	}
	
	public int addSpotLight(SpotLight light)
	{
		return lights.addSpotLight(light);
	}
	
	public boolean removeSpotLight(SpotLight light)
	{
		return lights.removeSpotLight(light);
	}
	
	public boolean removeSpotLight(int lightIndex)
	{
		return lights.removeSpotLight(lightIndex);
	}
	
	public void updateSpotLight(SpotLight light)
	{
		lights.updateSpotLight(light);
	}
	
	public void updateSpotLight(int lightIndex)
	{
		lights.updateSpotLight(lightIndex);
	}
	
	public void setDirLight(DirLight light)
	{
		lights.setDirLight(light);
	}
	
	public void setAmbientLight(LightColor ambient)
	{
		lights.setAmbientLight(ambient);
	}
	
	public interface LightHandler
	{
		public int addPointLight(PointLight light);
		
		public boolean removePointLight(PointLight light);
		
		public boolean removePointLight(int lightIndex);
		
		public void updatePointLight(PointLight light);
		
		public void updatePointLight(int lightIndex);
		
		public void clearPointLights();
		
		public int addSpotLight(SpotLight light);
		
		public boolean removeSpotLight(SpotLight light);
		
		public boolean removeSpotLight(int lightIndex);
		
		public void updateSpotLight(SpotLight light);
		
		public void updateSpotLight(int lightIndex);
		
		public void setDirLight(DirLight light);
		
		public void setAmbientLight(LightColor ambient);
	}
}