package graphics.gui;

import org.joml.*;

import graphics.*;

public class RSButton extends RSLabel
{
	int textureDefault, textureHovering, textureClicking;
	public float x, y, w, h;
	
	public RSButton(int textureDefault, int textureHovering, int textureClicking, float x, float y, float w, float h)
	{
		super(textureDefault);
		
		this.textureDefault = textureDefault;
		this.textureHovering = textureHovering;
		this.textureClicking = textureClicking;
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
	}
	
	public boolean hovering(int xpos, int ypos)
	{
		float x, y;
		x = (float) (xpos - Render.SCREEN_WIDTH / 2.0f) / (Render.SCREEN_WIDTH / 2.0f);
		y = (float) ((Render.SCREEN_HEIGHT - ypos) - Render.SCREEN_HEIGHT / 2.0f) / (Render.SCREEN_HEIGHT / 2.0f);
		
		if(x > (this.x - w / 2.0f) && x < (this.x + w / 2.0f) && y > (this.y - h / 2.0f) && y < (this.y + h / 2.0f))
		{
			texture = textureHovering;
			
			return true;
		}
		
		texture = textureDefault;
		
		return false;
	}
	
	public boolean clicking(int xpos, int ypos)
	{
		float x, y;
		x = (float) (xpos - Render.SCREEN_WIDTH / 2.0f) / (Render.SCREEN_WIDTH / 2.0f);
		y = (float) ((Render.SCREEN_HEIGHT - ypos) - Render.SCREEN_HEIGHT / 2.0f) / (Render.SCREEN_HEIGHT / 2.0f);
		
		if(x > (this.x - w / 2.0f) && x < (this.x + w / 2.0f) && y > (this.y - h / 2.0f) && y < (this.y + h / 2.0f))
		{
			texture = textureClicking;
			
			return true;
		}
		
		texture = textureDefault;
		
		return false;
	}
	
	@Override
	public float[] getTransformArray()
	{
		transform = new Matrix4f().translate(x, y, 0.0f).scale(w, h, 0.0f);
		
		return super.getTransformArray();
	}
}