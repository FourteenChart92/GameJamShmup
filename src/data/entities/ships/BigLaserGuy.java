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
	
	public BigLaserGuy(Vector3f pos) {
		
		super(
			new Entity2D(
				new Vector2f(pos.x, pos.z),
				new Hitbox2D[] {new Hitbox2D(new Vector2f(pos.x, pos.z), new Vector2f(0.0f), 0.0f, 18.0f, 18.0f)}
			),
			new Entity3D(pos, new Hitbox3D[] {new Hitbox3D(pos, new Vector3f(0.0f), new Vector3f(0.0f), 18.0f, 18.0f, 10.0f)}),
			decoder().importModel("popcorn/popcorn.rsr"),
			new BigLaserGuyPath(), 1000
		);
		
		this.pos = pos;
		
		model.setAnimation(new BigLaserGuyAnimation(pos));
		
	}
	
	@Override
	public void updateLogic(double dt) {}
	
}

class BigLaserGuyPath extends Path {
	
	@Override
	public void getTime(Vector3f pos, Vector3f rot, double dt) {}
	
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