package graphics.lights;

public abstract class Light
{
	public LightColor diffuse;
	public LightColor specular;
	
	public Light(LightColor diffuse, LightColor specular)
	{
		this.diffuse = diffuse;
		this.specular = specular;
	}
}