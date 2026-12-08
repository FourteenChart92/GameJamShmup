package graphics.models;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

import org.joml.*;

public abstract class Animation
{
	public Runnable onFinish;
	public double maxT;
	public double t;
	
	public Animation(Runnable onFinish, double maxT)
	{
		this.onFinish = onFinish;
		this.maxT = maxT;
	}
	
	public void updateTime(double dt)
	{
		t += dt;
		
		if(t >= maxT)
		{
			t = 0;
			
			if (onFinish != null) onFinish.run();
		}
	}
	
	public abstract Matrix4f getTransform(String name);
}