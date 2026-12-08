package graphics.models;

import org.joml.*;

import graphics.ImageTools;

public class Material
{
	public static final int DEFAULT_EMISSION = ImageTools.loadTexture("./data/textures/emission/emission_empty.png");
	
	public int diffuse;
	public int specular;
	public int emission;
	public float shininess;
	
	public Material(int diffuse, int specular, float shininess)
	{
		this.diffuse = diffuse;
		this.specular = specular;
		this.emission = DEFAULT_EMISSION;
		this.shininess = shininess;
	}
	
	public Material(int diffuse, int specular, int emission, float shininess)
	{
		this.diffuse = diffuse;
		this.specular = specular;
		this.emission = emission;
		this.shininess = shininess;
	}
}