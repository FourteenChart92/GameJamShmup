package data.entities.ships;

import org.joml.*;

import graphics.models.*;

import game.*;
import game.two.*;
import game.three.*;

import data.entities.projectiles.*;

import java.lang.Math;

import static game.Game.*;
import static game.STGTools.*;

public class BigLaserGuy extends Ship {
	
	Laser laserA, laserB;
	
	public BigLaserGuy(Vector3f pos) {
		
		super(
			new Entity2D(
				new Vector2f(pos.x, pos.z),
				new Hitbox2D[] {new Hitbox2D(new Vector2f(pos.x, pos.z), new Vector2f(0.0f), 0.0f, 18.0f, 18.0f)}
			),
			new Entity3D(pos, new Hitbox3D[] {new Hitbox3D(pos, new Vector3f(0.0f), new Vector3f(0.0f), 18.0f, 18.0f, 10.0f)}),
			decoder().importModel("popcorn/popcorn.rsr"),
			null, 1000
		);
		
		this.pos = pos;
		
		this.path = new BigLaserGuyPath();
		
		Vector3f direction = pointTo(pos, player().getPos());
		
		pitch = direction.x;
		yaw = (float) Math.toRadians(90.0f);
		
		model.setAnimation(new BigLaserGuyAnimation(pos));
		
	}
	
	double shotCooldown = 0.0;
	float pitch, yaw;
	
	@Override
	public void updateLogic(double dt)
	{
		if(shotCooldown <= 0.0)
		{
			yaw += 0.025f;
			bullet(new Vector3f(pos), new Vector3f(pitch, yaw, 0.0f), 30.0f, BulletType.TEST_BULLET);
			bullet(new Vector3f(pos), new Vector3f(pitch, (float) (2 * Math.PI) - yaw, 0.0f), 30.0f, BulletType.TEST_BULLET);
			
			shotCooldown = 0.025;
		}
		else shotCooldown -= dt;
	}
	
}

class BigLaserGuyPath extends Path {
	
	public BigLaserGuyPath() {
		super();
	}
	
	@Override
	public void getTime(Vector3f pos, Vector3f rot, double dt) {
		if (t < 5.0) pos.z += scrollSpeed() * dt;
	}
	
}

class BigLaserGuyAnimation extends Animation {
	
	Vector3f pos;
	
	public BigLaserGuyAnimation(Vector3f pos) {
		super(null, Double.MAX_VALUE); 
		this.pos = pos;
	}
	
	@Override
	public Matrix4f getTransform(String name) {
		
		if (name.equals("popcorn"))
			return new Matrix4f().translate(pos).rotate((float) Math.PI, 0.0f, 1.0f, 0.0f).scale(5.0f, 5.0f, 5.0f);
		
		return new Matrix4f();
		
	}
	
}