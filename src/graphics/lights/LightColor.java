package graphics.lights;

public class LightColor
{
	public float r;
	public float g;
	public float b;
	
	public LightColor(float r, float g, float b)
	{
		this.r = r;
		this.g = g;
		this.b = b;
	}
	
	public LightColor(int r, int g, int b)
	{
		this((float) r / 255.0f, (float) g / 255.0f, (float) b / 255.0f);
	}
	
	public LightColor(java.awt.Color color)
	{
		this(color.getRed(), color.getGreen(), color.getBlue());
	}
}