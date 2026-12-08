package game;

import org.joml.*;

public interface Path
{
	double t;
	
	public void getTime(Vector3f pos);
	
	public default void updateT(double dt)
	{
		t += dt;
	}
}